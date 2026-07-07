package com.xius.librarybuilder.agent.graph;

import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.state.AgentState;

@Component
public class EdgeRouter {

	public String next(AgentState state) {

		if (!state.getValidationResult().isValid()) {

			return "INTERRUPT";
		}

		if (!state.isApproved()) {

			return "APPROVAL";
		}

		return "TOOL";
	}
}
