package com.xius.librarybuilder.exception;


public class WorkflowCancelledException extends RuntimeException {

	public WorkflowCancelledException(String requestId) {

		super("Workflow request " + requestId + " was cancelled by the user");
	}
}
