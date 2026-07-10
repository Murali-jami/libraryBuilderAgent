package com.xius.librarybuilder.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xius.librarybuilder.agent.execution.WorkflowCancellationRegistry;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.agent.state.InMemoryStateStore;
import com.xius.librarybuilder.agent.graph.WorkflowGraph;
import com.xius.librarybuilder.agent.util.SessionUtil;
import com.xius.librarybuilder.dto.ApprovalRequest;
import com.xius.librarybuilder.dto.ResumeRequest;
import com.xius.librarybuilder.dto.WorkflowRequest;
import com.xius.librarybuilder.exception.SessionNotFoundException;
import com.xius.librarybuilder.model.ParsedIntent;

@Service
public class AgentWorkflowService {

	private static final Logger log = LoggerFactory.getLogger(AgentWorkflowService.class);

	@Autowired
	private WorkflowGraph workflowGraph;

	@Autowired
	private InMemoryStateStore stateStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private WorkflowCancellationRegistry cancellationRegistry;

	/**
	 * Initial workflow request
	 */
	public Object executeWorkflow(WorkflowRequest request) {

		boolean frontendSuppliedId = request.getRequestId() != null && !request.getRequestId().isBlank();

		String requestId = resolveRequestId(request.getRequestId());

		if (!frontendSuppliedId) {
			log.warn("/api/parser/workflow arrived with NO requestId - generated fallback requestId={}. "
					+ "This request can never be cancelled by the frontend, since the Stop button will "
					+ "call /cancel with a different id than this one. Check that the frontend is sending "
					+ "requestId in the request body.", requestId);
		} else {
			log.debug("/api/parser/workflow using frontend-supplied requestId={}", requestId);
		}

		AgentState state = new AgentState();

		state.setRequestId(requestId);

		state.setPrompt(request.getPrompt());

		state.setApproved(request.getApproved() != null && request.getApproved());

	
		cancellationRegistry.register(requestId);

		try {

			return workflowGraph.run(state);

		} finally {

			cancellationRegistry.unregister(requestId);
		}
	}


	public Object resumeWorkflow(ResumeRequest request) {

		AgentState state = stateStore.get(request.getSessionId());

		if (state == null) {

			throw new SessionNotFoundException("Session not found");
		}

		String requestId = resolveRequestId(request.getRequestId());

		state.setRequestId(requestId);

		if (request.getAdditionalInputs() != null) {

			state.getVariables().putAll(request.getAdditionalInputs());

			mergeIntoIntent(state, request.getAdditionalInputs());
		}

		cancellationRegistry.register(requestId);

		try {

			return workflowGraph.advance(state);

		} finally {

			cancellationRegistry.unregister(requestId);
		}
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

		String requestId = resolveRequestId(request.getRequestId());

		state.setRequestId(requestId);

		state.setApproved(true);

		cancellationRegistry.register(requestId);

		try {

			return workflowGraph.advance(state);

		} finally {

			cancellationRegistry.unregister(requestId);
		}
	}

	public boolean cancelWorkflow(String requestId) {

		return cancellationRegistry.cancel(requestId);
	}

	private String resolveRequestId(String requestId) {

		return (requestId != null && !requestId.isBlank()) ? requestId : SessionUtil.createSessionId();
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
