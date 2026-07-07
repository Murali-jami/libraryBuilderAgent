
package com.xius.librarybuilder.agent.tools;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.model.AgentContext;
import com.xius.librarybuilder.model.Benefit;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.service.AtpOrchestratorService;
import com.xius.librarybuilder.service.BucketService;
import com.xius.librarybuilder.service.BundleService;

@Component
public class ATPTool implements WorkflowTool {

	@Autowired
	private BucketService bucketService;
	@Autowired
	private BundleService bundleService;
	@Autowired
	private AtpOrchestratorService atpService;

	@Override
	public AgentContext execute(AgentContext context) {

		ParsedIntent intent = context.getIntent();

		List<String> bucketIds = new ArrayList<>();

		for (Benefit benefit : intent.getBenefits()) {

			String bucketId = bucketService.resolveOrCreateBucket(benefit);

			bucketIds.add(bucketId);
		}

		context.put("bucketIds", bucketIds);

		Long bundleId = bundleService.resolveOrCreateBundle(intent, bucketIds);

		context.put("bundleId", bundleId);

		AtpOrchestratorService.AtpResult result = atpService.createOrResolveAtp(intent);

		context.put("atpResult", result);

		return context;
	}
}