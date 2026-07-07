package com.xius.librarybuilder.agent.guardrails;

import org.springframework.stereotype.Component;

import com.xius.librarybuilder.exception.GuardrailException;

@Component
public class InputGuardrail {

	public void validate(String prompt) {

		if (prompt == null || prompt.isBlank()) {

			throw new GuardrailException("Prompt cannot be empty");
		}

		if (prompt.length() > 2000) {

			throw new GuardrailException("Prompt exceeds maximum length");
		}
	}
}