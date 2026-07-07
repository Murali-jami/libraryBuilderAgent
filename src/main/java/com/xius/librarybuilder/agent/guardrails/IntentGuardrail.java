package com.xius.librarybuilder.agent.guardrails;

import org.springframework.stereotype.Component;

import com.xius.librarybuilder.exception.GuardrailException;
import com.xius.librarybuilder.model.ParsedIntent;

@Component
public class IntentGuardrail {

	public void validate(ParsedIntent intent) {

		if (intent == null) {

			throw new GuardrailException("Unable to parse request");
		}

		if (intent.getObjectType() == null || intent.getObjectType().isBlank()) {

			throw new GuardrailException("Object type missing");
		}

		if (intent.getAction() == null || intent.getAction().isBlank()) {

			throw new GuardrailException("Action missing");
		}
	}
}
