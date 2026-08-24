package com.xius.librarybuilder.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xius.librarybuilder.agent.execution.WorkflowCancellationRegistry;
import com.xius.librarybuilder.exception.WorkflowCancelledException;
import com.xius.librarybuilder.model.ParsedIntent;

@Service
public class AiTariffParserService {

	private static final Logger log = LoggerFactory.getLogger(AiTariffParserService.class);

	private static final String COMMON_PROMPT_PATH = "prompts/common.st";
	private static final String CLASSIFICATION_RULES_PATH = "prompts/classification-rules.st";
	private static final String ATP_PROMPT_PATH = "prompts/atp.st";
	private static final String TP_PROMPT_PATH = "prompts/tp.st";
	private static final String TARIFF_PACKAGE_PROMPT_PATH = "prompts/tariff_package.st";

	private final ChatClient chatClient;
	private final ObjectMapper objectMapper;
	private final ExecutorService workflowExecutor;
	private final WorkflowCancellationRegistry cancellationRegistry;
	private final PromptPreProcessor preProcessor;
	private final IntentMergeService intentMergeService;
	private final ObjectTypeRouter objectTypeRouter;
	private final String commonPrompt;
	private final String classificationRulesPrompt;
	private final String atpPrompt;
	private final String tpPrompt;
	private final String tariffPackagePrompt;

	public AiTariffParserService(ChatClient.Builder builder, ObjectMapper objectMapper,
			ExecutorService workflowExecutor, WorkflowCancellationRegistry cancellationRegistry,
			PromptPreProcessor preProcessor, IntentMergeService intentMergeService,
			ObjectTypeRouter objectTypeRouter) {

		this.chatClient = builder.build();

		this.objectMapper = objectMapper.copy().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		this.workflowExecutor = workflowExecutor;

		this.cancellationRegistry = cancellationRegistry;
		this.preProcessor = preProcessor;
		this.intentMergeService = intentMergeService;
		this.objectTypeRouter = objectTypeRouter;

		this.commonPrompt = loadPrompt(COMMON_PROMPT_PATH);
		this.classificationRulesPrompt = loadPrompt(CLASSIFICATION_RULES_PATH);
		this.atpPrompt = loadPrompt(ATP_PROMPT_PATH);
		this.tpPrompt = loadPrompt(TP_PROMPT_PATH);
		this.tariffPackagePrompt = loadPrompt(TARIFF_PACKAGE_PROMPT_PATH);
	}

	public ParsedIntent parse(String userPrompt, String requestId) {

		long start = System.currentTimeMillis();

		if (userPrompt == null || userPrompt.isBlank()) {
			throw new RuntimeException("Prompt cannot be empty");
		}

		log.info("AI parsing started. requestId={}, promptLength={}", requestId, userPrompt.length());

		ParsedIntent partialIntent = preProcessor.extract(userPrompt);

		String systemPrompt = buildPrompt(userPrompt, partialIntent, requestId);

		String rawResponse = callModel(systemPrompt, userPrompt, requestId);

		log.debug("Raw model response:\n{}", rawResponse);

		String json = cleanJson(rawResponse);

		try {

			ParsedIntent aiIntent = objectMapper.readValue(json, ParsedIntent.class);

			validateParsedIntent(aiIntent);

			ParsedIntent finalIntent = intentMergeService.merge(partialIntent, aiIntent);

			log.info("Parsed intent: action={} objectType={} charge={} validity={} networkId={} renewal={}",
					finalIntent.getAction(), finalIntent.getObjectType(), finalIntent.getCharge(),
					finalIntent.getValidity(), finalIntent.getNetworkId(), finalIntent.getRenewal());

			log.info("AI parsing completed. durationMs={}", System.currentTimeMillis() - start);

			return finalIntent;

		} catch (WorkflowCancelledException e) {

			throw e;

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

	private String buildPrompt(String userPrompt, ParsedIntent preExtracted, String requestId) {

		ObjectTypeRouter.Route route = objectTypeRouter.classify(userPrompt);

		StringBuilder prompt = new StringBuilder(commonPrompt);

		switch (route) {

			case ATP -> {
				prompt.append(routeHint("ATP"));
				prompt.append(atpPrompt);
			}

			case TARIFF_PACKAGE -> {
				prompt.append(routeHint("TARIFF_PACKAGE"));
				prompt.append(tariffPackagePrompt);
			}

			case TP -> {
				prompt.append(routeHint("TP"));
				prompt.append(tpPrompt);
			}

			case AMBIGUOUS -> {
				prompt.append(classificationRulesPrompt);
				prompt.append(atpPrompt);
				prompt.append(tariffPackagePrompt);
				prompt.append(tpPrompt);
			}
		}

		String preExtractedSection = buildPreExtractedSection(preExtracted);
		prompt.append(preExtractedSection);

		String finalPrompt = prompt.toString();

		log.info("Prompt routed. requestId={}, route={}, promptChars={}", requestId, route, finalPrompt.length());

		return finalPrompt;
	}

	private String routeHint(String objectType) {

		return """


				=================================================
				ROUTING HINT
				=================================================

				Deterministic keyword analysis strongly suggests this request
				is about objectType "%s". The rules below are specific to
				that object type. Extract accordingly, and only deviate from
				"%s" if the prompt text clearly and unambiguously indicates a
				different object type.
				""".formatted(objectType, objectType);
	}

	private String buildPreExtractedSection(ParsedIntent pre) {

		if (pre == null) {
			return "";
		}

		Map<String, Object> known = new LinkedHashMap<>();

		if (pre.getNetworkId() != null) {
			known.put("networkId", pre.getNetworkId());
		}

		if (pre.getCharge() != null) {
			known.put("charge", pre.getCharge());
		}

		if (pre.getValidity() != null) {
			known.put("validity", pre.getValidity());
		}

		if (pre.getRenewal() != null) {
			known.put("renewal", pre.getRenewal());
		}

		if (known.isEmpty()) {
			return "";
		}

		String knownJson;

		try {

			knownJson = objectMapper.writeValueAsString(known);

		} catch (JsonProcessingException e) {

			log.warn("Failed to serialize pre-extracted values for prompt hint; continuing without hint.", e);
			return "";
		}

		return """


				=================================================
				PRE-EXTRACTED VALUES (AUTHORITATIVE — DO NOT OVERWRITE)
				=================================================

				The application has already extracted the following fields
				deterministically. Treat them as ground truth: return them in
				your JSON output exactly as given below, and do NOT spend
				effort re-deriving, second-guessing, or changing them.

				%s

				Focus your extraction on the remaining fields only (action,
				objectType, names, benefits, serviceTypes, tariffPlanType,
				and any of the fields above that are NOT listed here).
				""".formatted(knownJson);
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

	private String loadPrompt(String classpathLocation) {

		try {

			ClassPathResource resource = new ClassPathResource(classpathLocation);

			return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

		} catch (IOException e) {

			throw new RuntimeException("Unable to load prompt file: " + classpathLocation, e);
		}
	}
}
