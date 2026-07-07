package com.xius.librarybuilder.agent.tools;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.model.AgentContext;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.service.TariffPlanService;

@Component
public class TPTool implements WorkflowTool {

	@Autowired
	private TariffPlanService tariffPlanService;

	@Override
	public AgentContext execute(AgentContext context) {

		ParsedIntent intent = context.getIntent();

		Long servicePackageId = tariffPlanService.createTariffPlan(intent);

		context.put("servicePackageId", servicePackageId);

		return context;
	}
}