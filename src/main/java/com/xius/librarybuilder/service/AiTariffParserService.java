package com.xius.librarybuilder.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xius.librarybuilder.model.ParsedIntent;

@Service
public class AiTariffParserService {

	private static final Logger log = LoggerFactory.getLogger(AiTariffParserService.class);

	private final ChatClient chatClient;
	private final ObjectMapper objectMapper;

	public AiTariffParserService(ChatClient.Builder builder, ObjectMapper objectMapper) {

		this.chatClient = builder.build();

		this.objectMapper = objectMapper.copy().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	}

	public ParsedIntent parse(String userPrompt) {

		long start = System.currentTimeMillis();

		if (userPrompt == null || userPrompt.isBlank()) {
			throw new RuntimeException("Prompt cannot be empty");
		}

		log.info("AI parsing started. promptLength={}", userPrompt.length());

		String systemPrompt = loadPrompt();

		String rawResponse;

		try {

			rawResponse = chatClient.prompt().system(systemPrompt).user(userPrompt).call().content();

		} catch (Exception e) {

			log.error("Failed while calling AI model", e);

			throw new RuntimeException("Failed to get response from AI model", e);
		}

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