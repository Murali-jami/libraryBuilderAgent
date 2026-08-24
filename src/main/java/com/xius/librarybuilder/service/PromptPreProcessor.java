package com.xius.librarybuilder.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.model.ParsedIntent;


@Component
public class PromptPreProcessor {

    private static final Logger log = LoggerFactory.getLogger(PromptPreProcessor.class);

    // "network 16" | "network id 16" | "for network 16"
    private static final Pattern NETWORK =
            Pattern.compile("network\\s*(?:id)?\\s*(\\d+)",
                    Pattern.CASE_INSENSITIVE);

    // "validity 28 days" | "28 days"
    private static final Pattern VALIDITY =
            Pattern.compile("(\\d+)\\s*days?",
                    Pattern.CASE_INSENSITIVE);

    // "charge 299" | "price 299" | "cost 299" | "rs 299" | "₹299" | "$299"
    private static final Pattern CHARGE =
            Pattern.compile("(?:rs|₹|charge|price|cost|\\$)\\s*(\\d+)",
                    Pattern.CASE_INSENSITIVE);

    // "renewal" | "auto-renew" | "auto renew" | "auto-renewal" | "recurring"
    private static final Pattern RENEWAL =
            Pattern.compile("\\b(renewal|auto[- ]?renew(?:al)?|recurring)\\b",
                    Pattern.CASE_INSENSITIVE);


    public ParsedIntent extract(String prompt) {

        ParsedIntent intent = new ParsedIntent();

        if (prompt == null || prompt.isBlank()) {
            return intent;
        }

        extractNetwork(intent, prompt);
        extractValidity(intent, prompt);
        extractCharge(intent, prompt);
        extractRenewal(intent, prompt);

        log.debug("PreProcessor extracted: networkId={}, charge={}, validity={}, renewal={}",
                intent.getNetworkId(), intent.getCharge(), intent.getValidity(), intent.getRenewal());

        return intent;
    }

    private void extractNetwork(
            ParsedIntent intent,
            String prompt) {

        Matcher matcher = NETWORK.matcher(prompt);

        if (matcher.find()) {

            intent.setNetworkId(
                    Long.parseLong(
                            matcher.group(1)));
        }
    }

    private void extractValidity(
            ParsedIntent intent,
            String prompt) {

        Matcher matcher = VALIDITY.matcher(prompt);

        if (matcher.find()) {

            intent.setValidity(
                    Integer.parseInt(
                            matcher.group(1)));
        }
    }

    private void extractCharge(
            ParsedIntent intent,
            String prompt) {

        Matcher matcher = CHARGE.matcher(prompt);

        if (matcher.find()) {

            intent.setCharge(
                    Double.valueOf(
                            matcher.group(1)));
        }
    }

    private void extractRenewal(
            ParsedIntent intent,
            String prompt) {

        Matcher matcher = RENEWAL.matcher(prompt);

        if (matcher.find()) {

            intent.setRenewal(Boolean.TRUE);
        }

   
    }
}
