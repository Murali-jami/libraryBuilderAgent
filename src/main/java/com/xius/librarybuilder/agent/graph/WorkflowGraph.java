package com.xius.librarybuilder.agent.graph;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.xius.librarybuilder.agent.node.ApprovalNode;
import com.xius.librarybuilder.agent.node.InterruptNode;
import com.xius.librarybuilder.agent.node.ParseNode;
import com.xius.librarybuilder.agent.node.ValidationNode;
import com.xius.librarybuilder.agent.node.ToolNode;
import com.xius.librarybuilder.agent.state.AgentState;

@Service
public class WorkflowGraph {

	@Autowired
	private ParseNode parseNode;

	@Autowired
	private ValidationNode validationNode;

	@Autowired
	private InterruptNode interruptNode;

	@Autowired
	private ApprovalNode approvalNode;

	@Autowired
	private ToolNode toolNode;

	public Object run(AgentState state) {

		state = parseNode.execute(state);

		return advance(state);
	}

	/**
	 * Continues an in-flight session without re-parsing the original prompt. Used
	 * by /resume (after merging additionalInputs into the existing intent) and
	 * /approve (after flipping state.approved).
	 */
	public Object advance(AgentState state) {

		state = validationNode.execute(state);

		if (!state.getValidationResult().isValid()) {

			return interruptNode.execute(state);
		}

		if (!state.isApproved()) {

			return approvalNode.execute(state);
		}

		return toolNode.execute(state);
	}
}
