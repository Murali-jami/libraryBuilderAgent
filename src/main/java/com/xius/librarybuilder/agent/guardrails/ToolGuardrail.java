package com.xius.librarybuilder.agent.guardrails;

import org.springframework.stereotype.Component;

import com.xius.librarybuilder.exception.GuardrailException;
import com.xius.librarybuilder.model.ParsedIntent;

@Component
public class ToolGuardrail {

	public void validate(ParsedIntent intent) {

		if ("ATP".equalsIgnoreCase(intent.getObjectType())) {

			if (intent.getCharge() == null || intent.getCharge() <= 0) {

				throw new GuardrailException("Invalid charge");
			}

			if (intent.getValidity() == null || intent.getValidity() <= 0) {

				throw new GuardrailException("Invalid validity");
			}
		}
	}
}