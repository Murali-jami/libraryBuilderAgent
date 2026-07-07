//package com.xius.librarybuilder.agent.node;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.xius.librarybuilder.agent.guardrails.ToolGuardrail;
//import com.xius.librarybuilder.agent.state.AgentState;
//import com.xius.librarybuilder.agent.tools.ToolRegistry;
//import com.xius.librarybuilder.agent.tools.WorkflowTool;
//import com.xius.librarybuilder.model.AgentContext;
//import com.xius.librarybuilder.service.WorkflowDecisionService;
//
//@Component
//public class ToolNode {
//
//	@Autowired
//	private ToolRegistry toolRegistry;
//
//	@Autowired
//	private ToolGuardrail toolGuardrail;
//
//	@Autowired
//	private WorkflowDecisionService workflowDecisionService;
//
//	public AgentContext execute(AgentState state) {
//
//		String workflow = workflowDecisionService.determineWorkflow(state.getIntent());
//
//		WorkflowTool tool = toolRegistry.getTool(workflow);
//
//		toolGuardrail.validate(state.getIntent());
//
//		AgentContext context = new AgentContext();
//
//		context.setIntent(state.getIntent());
//
//		return tool.execute(context);
//	}
//}






package com.xius.librarybuilder.agent.node;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.agent.guardrails.ToolGuardrail;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.agent.tools.ToolRegistry;
import com.xius.librarybuilder.agent.tools.WorkflowTool;
import com.xius.librarybuilder.model.AgentContext;
import com.xius.librarybuilder.service.WorkflowDecisionService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ToolNode {

	@Autowired
	private ToolRegistry toolRegistry;

	@Autowired
	private ToolGuardrail toolGuardrail;

	@Autowired
	private WorkflowDecisionService workflowDecisionService;

	public AgentContext execute(AgentState state) {

		String workflow = workflowDecisionService.determineWorkflow(state.getIntent());

		log.info("Tool execution started. sessionId={}, workflow={}, atpName={}", state.getSessionId(), workflow,
				state.getIntent() != null ? state.getIntent().getAtpName() : null);

		WorkflowTool tool = toolRegistry.getTool(workflow);

		toolGuardrail.validate(state.getIntent());

		AgentContext context = new AgentContext();

		context.setIntent(state.getIntent());

		context.put("workflow", workflow);

		AgentContext result = tool.execute(context);

		log.info("Tool execution completed. sessionId={}, workflow={}, createdIds={}", state.getSessionId(), workflow,
				result.getData());

		return result;
	}
}
