package com.xius.librarybuilder.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import com.xius.librarybuilder.model.Benefit;
import com.xius.librarybuilder.model.ParsedIntent;

@Service
@Slf4j
public class WorkflowPreviewBuilder {

	public Object build(ParsedIntent intent, String workflow) {

		log.debug("Building workflow preview. workflow={}", workflow);

		if ("ATP_WORKFLOW".equals(workflow)) {
			return buildATP(intent);
		}

		if ("TARIFF_PACKAGE_WORKFLOW".equals(workflow)) {
			return buildTariffPackage(intent);
		}

		log.warn("No preview builder found for workflow={}", workflow);
		return null;
	}

	private Map<String, Object> buildATP(ParsedIntent intent) {

		Map<String, Object> atp = new LinkedHashMap<>();

		atp.put("name", intent.getAtpName());
		atp.put("description", "");
		atp.put("charge", intent.getCharge());
		atp.put("publicityCode", "");
		atp.put("renewalFlag", Boolean.TRUE.equals(intent.getRenewal()));
		atp.put("renewalCount", 0);

		if (intent.getValidity() != null) {
			atp.put("validity", intent.getValidity() + " days");
		}

		Map<String, Object> bundle = new LinkedHashMap<>();

		bundle.put("name", intent.getBundleName());
		List<Map<String, Object>> buckets = new ArrayList<>();

		if (intent.getBenefits() != null) {

			for (Benefit benefit : intent.getBenefits()) {

				Map<String, Object> bucket = new LinkedHashMap<>();

				bucket.put("name", intent.getBucketName());
				bucket.put("usageType", benefit.getType());

				if (Boolean.TRUE.equals(benefit.getUnlimited())) {

					bucket.put("units", "UNLIMITED");
				} else {

					bucket.put("quantity", benefit.getQuantity());

					bucket.put("unit", benefit.getUnit());
				}

				buckets.add(bucket);
			}
		}

		bundle.put("buckets", buckets);

		atp.put("bundle", bundle);

		return Map.of("ATP", atp);
	}

	private Map<String, Object> buildTariffPackage(ParsedIntent intent) {

		List<Map<String, Object>> datps = new ArrayList<>();

		if (intent.getBenefits() != null) {

			for (Benefit benefit : intent.getBenefits()) {

				Map<String, Object> datp = new LinkedHashMap<>();

				datp.put("usageType", benefit.getType());

				if (Boolean.TRUE.equals(benefit.getUnlimited())) {

					datp.put("units", "UNLIMITED");
				} else {

					datp.put("units", benefit.getQuantity() + " " + benefit.getUnit());
				}

				datps.add(datp);
			}
		}

		Map<String, Object> tariffPackage = new LinkedHashMap<>();

		tariffPackage.put("name", intent.getTariffPackageName());

		tariffPackage.put("charge", intent.getCharge());

		tariffPackage.put("publicityCode", "");

		Map<String, Object> tariffPlan = new LinkedHashMap<>();

		tariffPlan.put("name", null);

		Set<String> usageTypes = new LinkedHashSet<>();

		if (intent.getBenefits() != null) {

			for (Benefit benefit : intent.getBenefits()) {

				usageTypes.add(benefit.getType());
			}
		}

		tariffPlan.put("usageTypes", usageTypes);

		tariffPackage.put("tariffPlan", tariffPlan);
		tariffPackage.put("DATP", datps);

		tariffPackage.put("AATP", new ArrayList<>());

		return Map.of("ElementsTariffPackage", tariffPackage);
	}
}