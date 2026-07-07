package com.xius.librarybuilder.agent.node;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.agent.state.InMemoryStateStore;
import com.xius.librarybuilder.agent.util.SessionUtil;
import com.xius.librarybuilder.model.WorkflowResponse;
import com.xius.librarybuilder.service.WorkflowDecisionService;
import com.xius.librarybuilder.service.WorkflowPreviewBuilder;

@Component
public class ApprovalNode {

	@Autowired
	private WorkflowPreviewBuilder workflowPreviewBuilder;

	@Autowired
	private WorkflowDecisionService workflowDecisionService;

	@Autowired
	private InMemoryStateStore stateStore;

	public WorkflowResponse execute(AgentState state) {

		String workflow = workflowDecisionService.determineWorkflow(state.getIntent());

		String sessionId = state.getSessionId() != null ? state.getSessionId() : SessionUtil.createSessionId();

		state.setSessionId(sessionId);

		state.setCurrentStep("WAITING_FOR_APPROVAL");

		stateStore.save(state);

		WorkflowResponse response = new WorkflowResponse();

		response.setStatus("APPROVAL_REQUIRED");

		response.setSessionId(sessionId);

		response.setPreview(workflowPreviewBuilder.build(state.getIntent(), workflow));

		return response;
	}
}
