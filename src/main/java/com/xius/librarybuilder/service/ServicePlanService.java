package com.xius.librarybuilder.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.config.ServicePlanProperties;
import com.xius.librarybuilder.dto.ServicePlanRequest;
import com.xius.librarybuilder.repository.ServicePlanRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ServicePlanService {

	private final ServicePlanRepository servicePlanRepository;
	private final ServicePlanProperties servicePlanProperties;

	public Long resolveOrCreateServicePlan(String serviceKey, String explicitDesc, Long bundleId) {

		log.info("Service plan resolve started. serviceKey={}, explicitDesc={}, bundleId={}", serviceKey, explicitDesc,
				bundleId);

		ServicePlanRequest request = buildRequest(serviceKey, explicitDesc, bundleId);

		validateRequest(request);

		log.info("Checking service plan in DB. desc={}, networkId={}, typeOfService={}, bundleId={}",
				request.getServicePlanDesc(), request.getNetworkId(), request.getTypeOfService(),
				request.getBundleId());

		Optional<Long> existing = servicePlanRepository.findExistingServicePlan(request);

		if (existing.isPresent()) {
			log.info("Service plan REUSED from DB. servicePlanId={}, desc={}", existing.get(),
					request.getServicePlanDesc());
			return existing.get();
		}

		Long servicePlanId = servicePlanRepository.getNextServicePlanSequence();

		log.info(
				"Service plan not found in DB. Creating new. servicePlanId={}, desc={}, networkId={}, type={}, typeOfService={}, bundleId={}",
				servicePlanId, request.getServicePlanDesc(), request.getNetworkId(), request.getServicePlanType(),
				request.getTypeOfService(), request.getBundleId());

		servicePlanRepository.createServicePlan(servicePlanId, request);

		log.info("Service plan CREATED successfully. servicePlanId={}, desc={}", servicePlanId,
				request.getServicePlanDesc());

		return servicePlanId;
	}

	private ServicePlanRequest buildRequest(String serviceKey, String explicitDesc, Long bundleId) {

		ServicePlanProperties.Common common = servicePlanProperties.getCommon();

		String normalizedServiceKey = normalize(serviceKey);

		ServicePlanRequest request = new ServicePlanRequest();

		request.setServicePlanDesc(explicitDesc != null && !explicitDesc.isBlank() ? explicitDesc
				: generateServicePlanName(normalizedServiceKey));

		request.setBundleId(bundleId != null ? String.valueOf(bundleId) : null);

		request.setNetworkId(common.getNetworkId());
		request.setPriority(common.getPriority());
		request.setStatus(common.getStatus());
		request.setCreatedBy(common.getCreatedBy());
		request.setServicePlanFreqFromHrs(common.getPlanHoursFrom());
		request.setServicePlanFreqToHrs(common.getPlanHoursTo());
		request.setLimitedHoursYn(common.getLimitedHoursYn());
		request.setLimitedNetworksYn(common.getLimitedNetworksYn());
		request.setBndlWithSpYn(common.getBndlWithSpYn());
		request.setGroupsAllowed(common.getGroupsAllowed());
		request.setZoneBasedVipPlanFlagYn(common.getZoneBasedVipPlanFlagYn());

		Map<String, Map<String, Object>> ratingTypes = servicePlanProperties.getRating().getTypes();

		Map<String, Map<String, Object>> billingTypes = servicePlanProperties.getBilling().getTypes();

		if (ratingTypes != null && ratingTypes.containsKey(normalizedServiceKey)) {

			applyRatingType(request, normalizedServiceKey, ratingTypes.get(normalizedServiceKey));

		} else if (billingTypes != null && billingTypes.containsKey(normalizedServiceKey)) {

			applyBillingType(request, normalizedServiceKey, billingTypes.get(normalizedServiceKey));

		} else {
			throw new RuntimeException(
					"Unknown service plan key. Not found under rating or billing types: " + normalizedServiceKey);
		}

		return request;
	}

	private void applyRatingType(ServicePlanRequest request, String serviceKey, Map<String, Object> override) {

		Map<String, String> defaults = servicePlanProperties.getRating().getDefaults();

		request.setServicePlanType(servicePlanProperties.getRating().getServicePlanType());
		request.setTypeOfService(asInt(override.get("typeOfService")));

		request.setAllowMtc(stringOf(override, "allowMtc", safeDefault(defaults, "allowMtc")));
		request.setAllowMoc(stringOf(override, "allowMoc", safeDefault(defaults, "allowMoc")));
		request.setAllowNldMo(stringOf(override, "allowNldMo", safeDefault(defaults, "allowNldMo")));
		request.setAllowIldMo(stringOf(override, "allowIldMo", safeDefault(defaults, "allowIldMo")));
		request.setRatingType(stringOf(override, "ratingType", safeDefault(defaults, "ratingType")));
		request.setAllowData(stringOf(override, "allowData", safeDefault(defaults, "allowData")));
		request.setAllowNtnlRmData(stringOf(override, "allowNtnlRmData", safeDefault(defaults, "allowNtnlRmData")));
		request.setAllowIntRmData(stringOf(override, "allowIntRmData", safeDefault(defaults, "allowIntRmData")));

		String groupsAllowedOverride = stringOf(override, "groupsAllowed", null);
		if (groupsAllowedOverride != null) {
			request.setGroupsAllowed(groupsAllowedOverride);
		}

		String limitedNetworksOverride = stringOf(override, "limitedNetworksYn", null);
		if (limitedNetworksOverride != null) {
			request.setLimitedNetworksYn(limitedNetworksOverride);
		}

		String zoneBasedOverride = stringOf(override, "zoneBasedVipPlanFlagYn", null);
		if (zoneBasedOverride != null) {
			request.setZoneBasedVipPlanFlagYn(zoneBasedOverride);
		}

		log.debug("Applied rating config. serviceKey={}, typeOfService={}", serviceKey, request.getTypeOfService());
	}

	private void applyBillingType(ServicePlanRequest request, String serviceKey, Map<String, Object> override) {

		request.setServicePlanType(servicePlanProperties.getBilling().getServicePlanType());
		request.setTypeOfService(asInt(override.get("typeOfService")));

		request.setAllowMtc(stringOf(override, "allowMtc", null));
		request.setAllowMoc(stringOf(override, "allowMoc", null));
		request.setAllowNldMo(stringOf(override, "allowNldMo", null));
		request.setAllowIldMo(stringOf(override, "allowIldMo", null));
		request.setAllowData(stringOf(override, "allowData", null));
		request.setAllowNtnlRmData(stringOf(override, "allowNtnlRmData", null));
		request.setAllowIntRmData(stringOf(override, "allowIntRmData", null));
		request.setRatingType(stringOf(override, "ratingType", null));

		log.debug("Applied billing config. serviceKey={}, typeOfService={}", serviceKey, request.getTypeOfService());
	}

	private String safeDefault(Map<String, String> defaults, String key) {
		if (defaults == null) {
			return null;
		}
		return defaults.get(key);
	}

	private String stringOf(Map<String, Object> override, String key, String fallback) {
		if (override == null) {
			return fallback;
		}

		Object val = override.get(key);
		return val != null ? val.toString() : fallback;
	}

	private Integer asInt(Object val) {
		if (val == null) {
			return null;
		}

		if (val instanceof Number number) {
			return number.intValue();
		}

		return Integer.valueOf(val.toString());
	}

	private String generateServicePlanName(String serviceKey) {
		return "SP_" + serviceKey;
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return value.trim().toUpperCase().replace(" ", "_").replace("-", "_");
	}

	private void validateRequest(ServicePlanRequest request) {

		if (request.getNetworkId() == null) {
			throw new RuntimeException("Network id required for service plan");
		}

		if (request.getTypeOfService() == null) {
			throw new RuntimeException("Type of service could not be resolved for service plan");
		}

		if (!List.of("R", "B").contains(request.getServicePlanType())) {
			throw new RuntimeException("Service plan type must be R or B");
		}

		if (request.getServicePlanDesc() == null || request.getServicePlanDesc().isBlank()) {
			throw new RuntimeException("Service plan description required");
		}
	}
}