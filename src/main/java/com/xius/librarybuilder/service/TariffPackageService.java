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

/**
 * Orchestrates the "Tariff Plan" workflow (objectType = TARIFF_PACKAGE).
 *
 * Mirrors {@link AtpOrchestratorService} so both workflows follow the same
 * shape: resolve/create the parent object, resolve/create a service plan per
 * benefit, map the plans in, then resolve/create the periodic charge.
 *
 * Reuses the SAME service classes ATP uses (ServicePlanService,
 * PeriodicChargeService) — only the parent-object repository differs
 * (TariffPackageRepository instead of Bundle/Bucket).
 */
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

		// Step 1: resolve/create the Tariff Package (Tariff Plan) header row
		Long tariffPackageId = tariffPackageRepository.createTariffPackage(intent);
		log.info("Tariff package resolved. tariffPackageId={}", tariffPackageId);

		// Step 2: resolve/create the periodic charge (shared logic with ATP workflow)
		BigDecimal charge = intent.getCharge() != null ? BigDecimal.valueOf(intent.getCharge()) : null;

		Optional<String> chargeId = periodicChargeService.resolveOrCreatePeriodicCharge(tariffPackageId, networkId,
				charge);

		chargeId.ifPresent(id -> log.info("Periodic charge resolved. chargeId={}", id));

		// Step 3: resolve/create a service plan per benefit and map it to the tariff
		// package
		// DATP = default/base plan tied to the package, AATP = additional/add-on plan
		String tariffPlanType = intent.getTariffPlanType() != null ? intent.getTariffPlanType() : "DATP";

		List<Long> servicePlanIds = new ArrayList<>();
		int priority = 1;

		for (Benefit benefit : intent.getBenefits()) {
			try {
				// no bundleId — Tariff Plan service plans aren't bundle-scoped
				Long servicePlanId = servicePlanService.resolveOrCreateServicePlan(benefit.getType(), null, null);

				servicePlanIds.add(servicePlanId);

				tariffPackageRepository.mapServicePlanToTariffPackage(networkId, tariffPackageId, servicePlanId,
						tariffPlanType, chargeId.orElse(null), priority++);

				log.info("Service plan mapped to tariff plan. benefitType={}, servicePlanId={}, tariffPlanType={}",
						benefit.getType(), servicePlanId, tariffPlanType);

			} catch (RuntimeException ex) {
				log.warn("Skipping service plan for benefitType={}. reason={}", benefit.getType(), ex.getMessage());
			}
		}

		log.info("Tariff Plan orchestration completed. tariffPackageId={}, servicePlanIds={}, chargeId={}",
				tariffPackageId, servicePlanIds, chargeId.orElse(null));

		return new TariffPackageResult(tariffPackageId, servicePlanIds, chargeId.orElse(null));
	}

	public record TariffPackageResult(Long tariffPackageId, List<Long> servicePlanIds, String periodicChargeId) {
	}
}
