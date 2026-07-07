package com.xius.librarybuilder.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.config.TariffPlanProperties;
import com.xius.librarybuilder.dto.TariffPlanRequest;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.repository.TariffPlanRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TariffPlanService {

	private final TariffPlanRepository repository;

	private final TariffPlanProperties properties;

	private final ServicePlanCloneService servicePlanCloneService;

	public Long createTariffPlan(ParsedIntent intent) {

		Long servicePackageId = repository.getNextServicePackageId();

		TariffPlanRequest request = buildRequest(intent, servicePackageId);

		repository.createTariffPlan(servicePackageId, request);

		servicePlanCloneService.createServicePlansAndMappings(request.getServiceTypes(), servicePackageId,
				request.getNetworkId());

		return servicePackageId;
	}

	private TariffPlanRequest buildRequest(ParsedIntent intent, Long servicePackageId) {

		TariffPlanRequest request = new TariffPlanRequest();

		request.setTariffPlanName(
				intent.getTariffPlanName() != null ? intent.getTariffPlanName() + "_TP_" + servicePackageId
						: "TP_" + servicePackageId);

		request.setNetworkId(properties.getNetworkId());

		request.setAspType(properties.getAspType());

		request.setEndDate(LocalDate.now().plusDays(properties.getValidityDays())
				.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

		request.setServiceTypes(intent.getServiceTypes());

		return request;
	}
}