package com.xius.librarybuilder.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.xius.librarybuilder.dto.ApprovalRequest;
import com.xius.librarybuilder.dto.ResumeRequest;
import com.xius.librarybuilder.dto.WorkflowRequest;
import com.xius.librarybuilder.service.AgentWorkflowService;

@RestController
@RequestMapping("/api/parser")
@CrossOrigin(origins = "*")
public class ParserController {

	@Autowired
	private AgentWorkflowService agentWorkflowService;

	@PostMapping("/workflow")
	public Object workflow(@RequestBody WorkflowRequest request) {

		return agentWorkflowService.executeWorkflow(request);
	}

	@PostMapping("/resume")
	public Object resume(@RequestBody ResumeRequest request) {

		return agentWorkflowService.resumeWorkflow(request);
	}

	@PostMapping("/approve")
	public Object approve(@RequestBody ApprovalRequest request) {

		return agentWorkflowService.approveWorkflow(request);
	}
}