package com.xius.librarybuilder.agent.tools;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.model.AgentContext;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.service.PeriodicChargeService;
import com.xius.librarybuilder.service.TariffPackageService;
import com.xius.librarybuilder.service.TariffPackageService.TariffPackageResult;

@Component
public class TariffPackageTool implements WorkflowTool {

	@Autowired
	private PeriodicChargeService periodicChargeService;

	@Autowired
	private ATPTool atpTool;

	@Autowired
	private TPTool tpTool;

	@Autowired
	private TariffPackageService tariffPackageService;

	@Override
	public AgentContext execute(AgentContext context) {

		// ParsedIntent intent = context.getIntent();

		// // Step 1 - Create/Resolve Charge
		// String chargeId =
		// periodicChargeService
		// .resolveOrCreatePeriodicCharge(
		// intent);

		// context.put("chargeId", chargeId);

		// // Step 2 - Create/Resolve ATP
		// context = atpTool.execute(context);

		// Long atpId =
		// (Long) context.get("atpId");

		// // Step 3 - Create/Resolve TP
		// context = tpTool.execute(context);

		// Long tpId =
		// (Long) context.get("tpId");

		// // Step 4 - Create Tariff Package
		// TariffPackageResult result =
		// tariffPackageService
		// .createOrResolveTariffPackage(
		// intent,
		// tpId,
		// atpId,
		// chargeId);

		// context.put(
		// "tariffPackageResult",
		// result);

		return context;
	}
}