package com.xius.librarybuilder.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xius.librarybuilder.service.AgentWorkflowService;

/**
 * Matches the frontend's workflowService.cancelWorkflow(requestId), which
 * posts to /api/workflow/cancel/{requestId} - deliberately a separate
 * controller from ParserController (which lives under /api/parser) rather
 * than a differently-prefixed path on the same class.
 */
@RestController
@RequestMapping("/api/workflow")
@CrossOrigin(origins = "*")
public class WorkflowController {

	private static final Logger log = LoggerFactory.getLogger(WorkflowController.class);

	@Autowired
	private AgentWorkflowService agentWorkflowService;

	@PostMapping("/cancel/{requestId}")
	public Map<String, Object> cancel(@PathVariable String requestId) {

		log.info("Received cancel request for requestId={}", requestId);

		boolean found = agentWorkflowService.cancelWorkflow(requestId);

		log.info("Cancel result for requestId={}: {}", requestId, found ? "FOUND_AND_CANCELLED" : "NOT_FOUND");

		Map<String, Object> response = new LinkedHashMap<>();

		response.put("status", found ? "CANCEL_REQUESTED" : "NOT_FOUND");

		response.put("requestId", requestId);

		return response;
	}
}
