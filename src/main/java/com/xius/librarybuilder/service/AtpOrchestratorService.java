package com.xius.librarybuilder.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.model.Benefit;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.repository.ServicePackageRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AtpOrchestratorService {

	private final BucketService bucketService;
	private final BundleService bundleService;
	private final ServicePlanService servicePlanService;
	// private final PeriodicChargeService periodicChargeService;
	private final ServicePackageRepository servicePackageRepository;

	public AtpResult createOrResolveAtp(ParsedIntent intent) {

		if (intent.getBenefits() == null || intent.getBenefits().isEmpty()) {
			throw new RuntimeException("At least one benefit is required to build an ATP");
		}

		Long networkId = intent.getNetworkId() != null ? intent.getNetworkId() : 16L;

		log.info("ATP orchestration started. atpName={}, networkId={}, benefitCount={}", intent.getAtpName(), networkId,
				intent.getBenefits().size());

		List<String> bucketIds = new ArrayList<>();

		for (Benefit benefit : intent.getBenefits()) {
			String bucketId = bucketService.resolveOrCreateBucket(benefit);
			bucketIds.add(bucketId);
			log.info("Bucket resolved. benefitType={}, bucketId={}", benefit.getType(), bucketId);
		}

		Long bundleId = bundleService.resolveOrCreateBundle(intent, bucketIds);

		log.info("Bundle resolved. bundleId={}, bucketIds={}", bundleId, bucketIds);

		List<Long> servicePlanIds = new ArrayList<>();

		for (Benefit benefit : intent.getBenefits()) {
			try {
				Long servicePlanId = servicePlanService.resolveOrCreateServicePlan(benefit.getType(), null, bundleId);

				servicePlanIds.add(servicePlanId);

				log.info("Service plan resolved. benefitType={}, servicePlanId={}", benefit.getType(), servicePlanId);

			} catch (RuntimeException ex) {
				log.warn("Skipping service plan for benefitType={}. reason={}", benefit.getType(), ex.getMessage());
			}
		}

		BigDecimal charge = intent.getCharge() != null ? BigDecimal.valueOf(intent.getCharge()) : null;

		// Optional<String> periodicChargeId = periodicChargeService.resolveOrCreatePeriodicCharge(bundleId, networkId,
		// 		charge);

		// String chargeId = periodicChargeId.orElse(null);

		// log.info("Periodic charge resolved. chargeId={}", chargeId);

		Long servicePackageId;

		if (intent.getAtpName() != null) {

			Optional<Long> existing = servicePackageRepository.findExistingAtp(networkId, intent.getAtpName());

			if (existing.isPresent()) {
				servicePackageId = existing.get();

				log.info("ATP REUSED from DB. servicePackageId={}, atpName={}", servicePackageId, intent.getAtpName());

			} else {
				servicePackageId = servicePackageRepository.createAtp(
				        intent.getAtpName(),
				        networkId,
				        null,
				        charge,
				        intent.getValidity(),
				        intent.getValidity());

				log.info("ATP CREATED. servicePackageId={}, atpName={}", servicePackageId, intent.getAtpName());
			}

		} else {
			servicePackageId = servicePackageRepository.createAtp(
			        null,
			        networkId,
			        null,
			        charge,
			        intent.getValidity(),
			        intent.getValidity());

			log.info("ATP CREATED without name. servicePackageId={}", servicePackageId);
		}

		for (Long servicePlanId : servicePlanIds) {
			servicePackageRepository.mapServicePlanToAtp(servicePackageId, servicePlanId, networkId);
		}

		log.info("Service plans mapped to ATP. servicePackageId={}, servicePlanIds={}", servicePackageId,
				servicePlanIds);

		servicePackageRepository.mapBundleToAtp(servicePackageId, bundleId, networkId);

		log.info("Bundle mapped to ATP. servicePackageId={}, bundleId={}", servicePackageId, bundleId);

		log.info(
				"ATP orchestration completed. servicePackageId={}, bundleId={}, bucketIds={}, servicePlanIds={}, chargeId={}",
				servicePackageId, bundleId, bucketIds, servicePlanIds);

		return new AtpResult(servicePackageId, bundleId, bucketIds, servicePlanIds);
	}

	public record AtpResult(Long servicePackageId, Long bundleId, List<String> bucketIds, List<Long> servicePlanIds) {
	}
}