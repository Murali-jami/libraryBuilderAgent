package com.xius.librarybuilder.service;

import org.springframework.stereotype.Service;

import com.xius.librarybuilder.model.ParsedIntent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class WorkflowDecisionService {

	public String determineWorkflow(ParsedIntent intent) {

		if (intent == null || intent.getObjectType() == null) {
			log.warn("Unable to determine workflow. intent/objectType is null");
			return "UNKNOWN_WORKFLOW";
		}

		String workflow;

		switch (intent.getObjectType()) {
		case "TP":
			workflow = "TP_WORKFLOW";
			break;
		case "ATP":
			workflow = "ATP_WORKFLOW";
			break;
		case "TARIFF_PACKAGE":
			workflow = "TARIFF_PACKAGE_WORKFLOW";
			break;
		default:
			workflow = "UNKNOWN_WORKFLOW";
			break;
		}

		log.info("Workflow determined. objectType={}, workflow={}", intent.getObjectType(), workflow);
		return workflow;
	}
}
