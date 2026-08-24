package com.xius.librarybuilder.service;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Deterministic prompt router.
 *
 * <p><b>This class does NOT extract business intent and never writes to
 * {@code ParsedIntent}.</b> Its only job is infrastructure-level: deciding
 * which specialized prompt fragment to send to the LLM, so the model isn't
 * handed 500+ lines of rules for object types the request obviously isn't
 * about. The final {@code objectType} field on the {@code ParsedIntent} is
 * still produced and owned exclusively by the LLM, exactly as the Hybrid
 * Parsing Architecture requires — this router's guess is only ever used to
 * pick a prompt, never to populate the intent itself.
 *
 * <p>This mirrors how real-time, cost-sensitive agent systems typically
 * route requests: a cheap, near-zero-latency classifier (regex/keyword
 * rules here — no model call, no extra round trip) picks a specialist
 * prompt for the common/confident case, and falls back to a generalist
 * prompt carrying the full disambiguation logic whenever the signal isn't
 * clear enough. That keeps the fast path fast without ever sacrificing
 * correctness on ambiguous natural-language requests (e.g. "gaming offer",
 * "student pack"), which still get the full prompt and let the LLM decide.
 *
 * <p>The keyword rules below are a direct, faithful port of the
 * OBJECT TYPE CLASSIFICATION / DISAMBIGUATION RULES that used to live only
 * in the monolithic prompt template, so routing behavior stays consistent
 * with what the LLM itself would have concluded — this is classification
 * confidence, not new business logic.
 */
@Component
public class ObjectTypeRouter {

    private static final Logger log = LoggerFactory.getLogger(ObjectTypeRouter.class);

    public enum Route {
        ATP,
        TARIFF_PACKAGE,
        TP,
        /** Router isn't confident; caller should fall back to the full, combined prompt. */
        AMBIGUOUS
    }

    // Rule 1: ATP always wins if any of these appear.
    private static final Pattern ATP_TOKEN =
            Pattern.compile("\\bATP\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern ATP_KEYWORDS = Pattern.compile(
            "\\b(bundle|bucket|renewal|periodic charge|recurring charge|pack|AATP|DATP)\\b",
            Pattern.CASE_INSENSITIVE);

    // Rule 2: TARIFF_PACKAGE.
    private static final Pattern TARIFF_PACKAGE_PHRASE =
            Pattern.compile("\\btariff\\s+package\\b|\\btariff\\s+pack\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern DATP_AATP_TOKEN =
            Pattern.compile("\\b(DATP|AATP)\\b", Pattern.CASE_INSENSITIVE);

    // Rule 3: TP.
    private static final Pattern TARIFF_PLAN_PHRASE =
            Pattern.compile("\\btariff\\s+plan\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern TP_TOKEN =
            Pattern.compile("\\bTP\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern SERVICE_PACKAGE_PHRASE =
            Pattern.compile("\\bservice\\s+package\\b", Pattern.CASE_INSENSITIVE);

    /**
     * Classifies a raw user prompt into a routing decision using only the
     * high-confidence literal keyword rules — the same ones the model would
     * otherwise have to apply itself from the full prompt. Anything that
     * doesn't match a rule unambiguously returns {@link Route#AMBIGUOUS}.
     */
    public Route classify(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            return Route.AMBIGUOUS;
        }

        // Rule 1 — ATP always wins, regardless of any other keyword present.
        if (ATP_TOKEN.matcher(prompt).find() || ATP_KEYWORDS.matcher(prompt).find()) {
            log.debug("Router: matched ATP keyword -> route=ATP");
            return Route.ATP;
        }

        // Rule 2 — TARIFF_PACKAGE.
        if (TARIFF_PACKAGE_PHRASE.matcher(prompt).find() || DATP_AATP_TOKEN.matcher(prompt).find()) {
            log.debug("Router: matched TARIFF_PACKAGE keyword -> route=TARIFF_PACKAGE");
            return Route.TARIFF_PACKAGE;
        }

        // Rule 3 — TP.
        if (TARIFF_PLAN_PHRASE.matcher(prompt).find()
                || TP_TOKEN.matcher(prompt).find()
                || SERVICE_PACKAGE_PHRASE.matcher(prompt).find()) {
            log.debug("Router: matched TP keyword -> route=TP");
            return Route.TP;
        }

        // No literal keyword matched — this is exactly the case that needs
        // real semantic understanding (e.g. "student pack", "gaming
        // offer"). Don't guess; hand the model the full prompt instead.
        log.debug("Router: no confident keyword match -> route=AMBIGUOUS");
        return Route.AMBIGUOUS;
    }
}
