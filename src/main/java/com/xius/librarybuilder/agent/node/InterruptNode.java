package com.xius.librarybuilder.agent.node;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.service.InterruptService;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.agent.state.InMemoryStateStore;
import com.xius.librarybuilder.agent.util.SessionUtil;
import com.xius.librarybuilder.model.WorkflowResponse;

@Component
public class InterruptNode {

	@Autowired
	private InMemoryStateStore stateStore;

	@Autowired
	private InterruptService interruptService;

	public WorkflowResponse execute(AgentState state) {

		String sessionId = SessionUtil.createSessionId();

		state.setSessionId(sessionId);

		state.setCurrentStep("WAITING_FOR_INPUT");

		interruptService.interrupt(state, state.getValidationResult().getMessage());

		stateStore.save(state);

		WorkflowResponse response = new WorkflowResponse();

		response.setStatus("NEED_MORE_INFORMATION");

		response.setSessionId(sessionId);

		response.setMissingFields(state.getValidationResult().getMissingFields());

		return response;
	}
}