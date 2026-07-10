package com.xius.librarybuilder.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xius.librarybuilder.agent.execution.WorkflowCancellationRegistry;
import com.xius.librarybuilder.exception.WorkflowCancelledException;
import com.xius.librarybuilder.model.ParsedIntent;

@Service
public class AiTariffParserService {

	private static final Logger log = LoggerFactory.getLogger(AiTariffParserService.class);

	private final ChatClient chatClient;
	private final ObjectMapper objectMapper;
	private final ExecutorService workflowExecutor;
	private final WorkflowCancellationRegistry cancellationRegistry;

	public AiTariffParserService(ChatClient.Builder builder, ObjectMapper objectMapper,
			ExecutorService workflowExecutor, WorkflowCancellationRegistry cancellationRegistry) {

		this.chatClient = builder.build();

		this.objectMapper = objectMapper.copy().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		this.workflowExecutor = workflowExecutor;

		this.cancellationRegistry = cancellationRegistry;
	}

	public ParsedIntent parse(String userPrompt, String requestId) {

		long start = System.currentTimeMillis();

		if (userPrompt == null || userPrompt.isBlank()) {
			throw new RuntimeException("Prompt cannot be empty");
		}

		log.info("AI parsing started. requestId={}, promptLength={}", requestId, userPrompt.length());

		String systemPrompt = loadPrompt();

		String rawResponse = callModel(systemPrompt, userPrompt, requestId);

		log.debug("Raw model response:\n{}", rawResponse);

		String json = cleanJson(rawResponse);

		try {

			ParsedIntent intent = objectMapper.readValue(json, ParsedIntent.class);

			validateParsedIntent(intent);

			log.info("Parsed intent: action={} objectType={} charge={} validity={}", intent.getAction(),
					intent.getObjectType(), intent.getCharge(), intent.getValidity());

			log.info("AI parsing completed. durationMs={}", System.currentTimeMillis() - start);

			return intent;

		} catch (Exception e) {

			log.error("""
					JSON parse failed.

					Raw Response:
					{}

					Error:
					{}
					""", rawResponse, e.getMessage(), e);

			throw new RuntimeException("AI returned invalid JSON response", e);
		}
	}

	private String callModel(String systemPrompt, String userPrompt, String requestId) {

		Future<String> future = workflowExecutor.submit(
				() -> chatClient.prompt().system(systemPrompt).user(userPrompt).call().content());

		cancellationRegistry.registerTask(requestId, future);

		try {

			return future.get();

		} catch (CancellationException e) {

			throw new WorkflowCancelledException(requestId);

		} catch (InterruptedException e) {

			Thread.currentThread().interrupt();

			throw new WorkflowCancelledException(requestId);

		} catch (ExecutionException e) {

			log.error("Failed while calling AI model", e.getCause());

			throw new RuntimeException("Failed to get response from AI model", e.getCause());

		} finally {

			cancellationRegistry.unregisterTask(requestId);
		}
	}

	private void validateParsedIntent(ParsedIntent intent) {

		if (intent == null) {
			throw new RuntimeException("AI returned empty response");
		}

		if (intent.getAction() == null || intent.getAction().isBlank()) {

			throw new RuntimeException("AI response missing action");
		}

		if (intent.getObjectType() == null || intent.getObjectType().isBlank()) {

			throw new RuntimeException("AI response missing objectType");
		}
	}

	private String cleanJson(String raw) {

		if (raw == null || raw.isBlank()) {
			throw new RuntimeException("AI returned empty response");
		}

		String cleaned = raw.trim();

		if (cleaned.startsWith("```")) {

			int firstNewLine = cleaned.indexOf('\n');

			if (firstNewLine > 0) {
				cleaned = cleaned.substring(firstNewLine + 1);
			}

			if (cleaned.endsWith("```")) {
				cleaned = cleaned.substring(0, cleaned.lastIndexOf("```"));
			}

			cleaned = cleaned.trim();
		}

		return cleaned;
	}

	private String loadPrompt() {

		try {

			ClassPathResource resource = new ClassPathResource("prompts/tariff-parser.st");

			return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

		} catch (IOException e) {

			throw new RuntimeException("Unable to load prompt file", e);
		}
	}
}
