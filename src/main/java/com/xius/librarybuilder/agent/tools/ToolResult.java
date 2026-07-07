package com.xius.librarybuilder.agent.tools;

public class ToolResult {

	private boolean success;

	private String message;

	private Object data;

	public static ToolResult success(Object data) {

		ToolResult result = new ToolResult();

		result.success = true;

		result.data = data;

		return result;
	}

	public static ToolResult failure(String message) {

		ToolResult result = new ToolResult();

		result.success = false;

		result.message = message;

		return result;
	}

	public boolean isSuccess() {
		return success;
	}

	public String getMessage() {
		return message;
	}

	public Object getData() {
		return data;
	}
}
