package com.xius.librarybuilder.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.model.Benefit;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.repository.TariffPackageRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TariffPackageService {

	private final TariffPackageRepository tariffPackageRepository;
	private final ServicePlanService servicePlanService;
	private final PeriodicChargeService periodicChargeService;

	public TariffPackageResult createOrResolveTariffPackage(ParsedIntent intent) {

		log.info("Tariff Plan orchestration started. tariffPackageName={}, networkId={}, benefitCount={}",
				intent.getTariffPackageName(), intent.getNetworkId(),
				intent.getBenefits() != null ? intent.getBenefits().size() : 0);

		if (intent.getBenefits() == null || intent.getBenefits().isEmpty()) {
			throw new RuntimeException("At least one benefit (service) is required to build a Tariff Plan");
		}

		Long networkId = intent.getNetworkId() != null ? intent.getNetworkId() : 16L;

		Long tariffPackageId = tariffPackageRepository.createTariffPackage(intent);
		log.info("Tariff package resolved. tariffPackageId={}", tariffPackageId);

		BigDecimal charge = intent.getCharge() != null ? BigDecimal.valueOf(intent.getCharge()) : null;

		Optional<String> chargeId = periodicChargeService.resolveOrCreatePeriodicCharge(tariffPackageId, networkId,
				charge);

		chargeId.ifPresent(id -> log.info("Periodic charge resolved. chargeId={}", id));

		String tariffPlanType = intent.getTariffPlanType() != null ? intent.getTariffPlanType() : "DATP";

		List<Long> servicePlanIds = new ArrayList<>();
		int priority = 1;

		for (Benefit benefit : intent.getBenefits()) {
			try {
				Long servicePlanId = servicePlanService.resolveOrCreateServicePlan(benefit.getType(), null, null);

				servicePlanIds.add(servicePlanId);

				tariffPackageRepository.mapServicePackageToTariffPackage(networkId, tariffPackageId, servicePlanId,
						tariffPlanType, chargeId.orElse(null), priority++);

				log.info(
						"Service package mapped to tariff package. benefitType={}, servicePackageId={}, tariffPlanType={}",
						benefit.getType(), servicePlanId, tariffPlanType);

			} catch (RuntimeException ex) {
				log.warn("Skipping service package for benefitType={}. reason={}", benefit.getType(), ex.getMessage());
			}
		}

		log.info("Tariff Plan orchestration completed. tariffPackageId={}, servicePlanIds={}, chargeId={}",
				tariffPackageId, servicePlanIds, chargeId.orElse(null));

		return new TariffPackageResult(tariffPackageId, servicePlanIds, chargeId.orElse(null));
	}

	public record TariffPackageResult(Long tariffPackageId, List<Long> servicePlanIds, String periodicChargeId) {
	}
}
