package com.xius.librarybuilder.agent.node;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.model.ValidationResult;
import com.xius.librarybuilder.service.IntentValidationService;

@Component
public class ValidationNode {

	@Autowired
	private IntentValidationService validationService;

	public AgentState execute(AgentState state) {

		ValidationResult validation = validationService.validate(state.getIntent());

		state.setValidationResult(validation);

		return state;
	}
}
