package com.xius.librarybuilder.agent.node;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.guardrails.InputGuardrail;
import com.xius.librarybuilder.agent.guardrails.IntentGuardrail;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.service.AiTariffParserService;

@Component
public class ParseNode {

	@Autowired
	private AiTariffParserService parserService;

	@Autowired
	private InputGuardrail inputGuardrail;

	@Autowired
	private IntentGuardrail intentGuardrail;

	public AgentState execute(AgentState state) {

		inputGuardrail.validate(state.getPrompt());

		ParsedIntent intent = parserService.parse(state.getPrompt(), state.getRequestId());

		intentGuardrail.validate(intent);

		state.setIntent(intent);

		return state;
	}
}