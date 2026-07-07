package com.xius.librarybuilder.agent.guardrails;

import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class OutputGuardrail {

	public Map<String, Object> sanitize(Map<String, Object> response) {

		response.remove("stackTrace");
		response.remove("sql");
		response.remove("jdbcUrl");

		return response;
	}
}
