package com.xius.librarybuilder.agent.guardrails;

import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.xius.librarybuilder.exception.GuardrailException;

@Component
public class InputGuardrail {

    private static final int MAX_PROMPT_LENGTH = 1000;

    private static final Set<String> ACTIONS = Set.of(
            "create", "add", "build", "generate",
            "search", "find", "show", "list");

    private static final Pattern NETWORK_PATTERN =
            Pattern.compile("network\\s+\\d+", Pattern.CASE_INSENSITIVE);

    public void validate(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            throw new GuardrailException("Prompt cannot be empty");
        }

        prompt = prompt.trim();

        if (prompt.length() > MAX_PROMPT_LENGTH) {
            throw new GuardrailException(
                    "Prompt exceeds maximum length of " + MAX_PROMPT_LENGTH);
        }

        if (prompt.split("\\s+").length < 2) {
            throw new GuardrailException(
                    "Please provide more details.");
        }

        String lower = prompt.toLowerCase();

        if (Set.of("hi", "hello", "hey", "test")
                .contains(lower)) {

            throw new GuardrailException(
                    "Please provide a telecom request.");
        }

        boolean actionFound = ACTIONS.stream()
                .anyMatch(lower::contains);

        if (!actionFound) {
            throw new GuardrailException(
                    "Action not identified. Use create, search, find, show or list.");
        }
    }
}