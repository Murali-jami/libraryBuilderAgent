package com.xius.librarybuilder.agent.node;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.guardrails.OutputGuardrail;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.model.AgentContext;

@Component
public class ResponseNode {

	@Autowired
	private OutputGuardrail outputGuardrail;

	public Map<String, Object> execute(AgentState state, AgentContext context, Object preview, String workflow) {

		Map<String, Object> response = new LinkedHashMap<>();

		response.put("status", "READY");

		response.put("workflow", workflow);

		response.put("intent", state.getIntent());

		response.put("toolOutput", context.getData());

		return outputGuardrail.sanitize(response);
	}
}