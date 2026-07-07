package com.xius.librarybuilder.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.agent.state.InMemoryStateStore;
import com.xius.librarybuilder.agent.graph.WorkflowGraph;
import com.xius.librarybuilder.dto.ApprovalRequest;
import com.xius.librarybuilder.dto.ResumeRequest;
import com.xius.librarybuilder.dto.WorkflowRequest;
import com.xius.librarybuilder.exception.SessionNotFoundException;
import com.xius.librarybuilder.model.ParsedIntent;

@Service
public class AgentWorkflowService {

	@Autowired
	private WorkflowGraph workflowGraph;

	@Autowired
	private InMemoryStateStore stateStore;

	@Autowired
	private ObjectMapper objectMapper;

	/**
	 * Initial workflow request
	 */
	public Object executeWorkflow(WorkflowRequest request) {

		AgentState state = new AgentState();

		state.setPrompt(request.getPrompt());

		state.setApproved(request.getApproved() != null && request.getApproved());

		return workflowGraph.run(state);
	}

	/**
	 * Human-in-the-loop resume. Merges the answers the user just submitted directly
	 * onto the previously parsed intent, then re-validates without going back
	 * through the AI parser.
	 */
	public Object resumeWorkflow(ResumeRequest request) {

		AgentState state = stateStore.get(request.getSessionId());

		if (state == null) {

			throw new SessionNotFoundException("Session not found");
		}

		if (request.getAdditionalInputs() != null) {

			state.getVariables().putAll(request.getAdditionalInputs());

			mergeIntoIntent(state, request.getAdditionalInputs());
		}

		return workflowGraph.advance(state);
	}

	/**
	 * Approval endpoint
	 */
	public Object approveWorkflow(ApprovalRequest request) {

		AgentState state = stateStore.get(request.getSessionId());

		if (state == null) {

			throw new SessionNotFoundException("Session not found");
		}

		if (!Boolean.TRUE.equals(request.getApproved())) {

			return buildRejectedResponse();
		}

		state.setApproved(true);

		return workflowGraph.advance(state);
	}

	private void mergeIntoIntent(AgentState state, Map<String, Object> additionalInputs) {

		ParsedIntent intent = state.getIntent();

		if (intent == null) {
			intent = new ParsedIntent();
		}

		try {

			intent = objectMapper.updateValue(intent, additionalInputs);

		} catch (JsonMappingException e) {

			throw new RuntimeException("Failed to apply additional inputs to intent", e);
		}

		state.setIntent(intent);
	}

	private Object buildRejectedResponse() {

		return java.util.Map.of("status", "REJECTED",

				"message", "Workflow rejected by user");
	}
}
