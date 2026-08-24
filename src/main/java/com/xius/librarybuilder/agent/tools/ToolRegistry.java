package com.xius.librarybuilder.agent.tools;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ToolRegistry {

	@Autowired
	private ATPTool atpTool;

	@Autowired
	private TPTool tpTool;

	@Autowired
	private TariffPackageTool tariffPackageTool;

	public WorkflowTool getTool(String workflow) {

		return switch (workflow) {

		case "ATP_WORKFLOW" -> atpTool;

		case "TP_WORKFLOW" -> tpTool ;

		case "TARIFF_PACKAGE_WORKFLOW" -> tariffPackageTool;

		default -> throw new RuntimeException("Unsupported workflow : " + workflow);
		};
	}
}