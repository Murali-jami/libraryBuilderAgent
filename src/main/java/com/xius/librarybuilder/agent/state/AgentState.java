package com.xius.librarybuilder.agent.state;

import java.util.Map;

import java.util.concurrent.ConcurrentHashMap;

import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.model.ValidationResult;

public class AgentState {

	private String sessionId;

	private String requestId;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getPrompt() {
		return prompt;
	}

	public void setPrompt(String prompt) {
		this.prompt = prompt;
	}

	private String prompt;

	private ParsedIntent intent;

	private ValidationResult validationResult;

	private String currentStep;

	private boolean interrupted;

	private String interruptReason;

	/*
	 * New Fields
	 */

	private String workflow;

	private boolean approved;

	private Map<String, Object> toolOutputs = new ConcurrentHashMap<>();

	private Map<String, Object> variables = new ConcurrentHashMap<>();

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public ParsedIntent getIntent() {
		return intent;
	}

	public void setIntent(ParsedIntent intent) {
		this.intent = intent;
	}

	public ValidationResult getValidationResult() {
		return validationResult;
	}

	public void setValidationResult(ValidationResult validationResult) {
		this.validationResult = validationResult;
	}

	public String getCurrentStep() {
		return currentStep;
	}

	public void setCurrentStep(String currentStep) {
		this.currentStep = currentStep;
	}

	public boolean isInterrupted() {
		return interrupted;
	}

	public void setInterrupted(boolean interrupted) {
		this.interrupted = interrupted;
	}

	public String getInterruptReason() {
		return interruptReason;
	}

	public void setInterruptReason(String interruptReason) {
		this.interruptReason = interruptReason;
	}

	public String getWorkflow() {
		return workflow;
	}

	public void setWorkflow(String workflow) {
		this.workflow = workflow;
	}

	public boolean isApproved() {
		return approved;
	}

	public void setApproved(boolean approved) {
		this.approved = approved;
	}

	public Map<String, Object> getToolOutputs() {
		return toolOutputs;
	}

	public void setToolOutputs(Map<String, Object> toolOutputs) {
		this.toolOutputs = toolOutputs;
	}

	public Map<String, Object> getVariables() {
		return variables;
	}

	public void setVariables(Map<String, Object> variables) {
		this.variables = variables;
	}

	public void putVariable(String key, Object value) {

		variables.put(key, value);
	}

	public Object getVariable(String key) {

		return variables.get(key);
	}

	public void putToolOutput(String key, Object value) {

		toolOutputs.put(key, value);
	}

	public Object getToolOutput(String key) {

		return toolOutputs.get(key);
	}
}