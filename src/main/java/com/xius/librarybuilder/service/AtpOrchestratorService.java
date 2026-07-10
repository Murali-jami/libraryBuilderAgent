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
	private final ServicePlanCloneService servicePlanCloneService;
	private final ServicePackageRepository servicePackageRepository;

	public AtpResult createOrResolveAtp(ParsedIntent intent) {

		if (intent.getBenefits() == null || intent.getBenefits().isEmpty()) {
			throw new RuntimeException("At least one benefit is required to build an ATP");
		}

		Long networkId = intent.getNetworkId() != null
				? intent.getNetworkId()
				: 16L;

		log.info(
				"ATP orchestration started. atpName={}, networkId={}, benefitCount={}",
				intent.getAtpName(),
				networkId,
				intent.getBenefits().size());

		List<String> bucketIds = new ArrayList<>();

		for (Benefit benefit : intent.getBenefits()) {

			String bucketId = bucketService.resolveOrCreateBucket(benefit);

			bucketIds.add(bucketId);

			log.info(
					"Bucket resolved. benefitType={}, bucketId={}",
					benefit.getType(),
					bucketId);
		}

		Long bundleId = bundleService.resolveOrCreateBundle(intent, bucketIds);

		log.info(
				"Bundle resolved. bundleId={}, bucketIds={}",
				bundleId,
				bucketIds);

		BigDecimal charge = intent.getCharge() != null
				? BigDecimal.valueOf(intent.getCharge())
				: null;

		Long servicePackageId;

		if (intent.getAtpName() != null) {

			Optional<Long> existing = servicePackageRepository.findExistingAtp(
					networkId,
					intent.getAtpName());

			if (existing.isPresent()) {

				servicePackageId = existing.get();

				log.info(
						"ATP REUSED from DB. servicePackageId={}, atpName={}",
						servicePackageId,
						intent.getAtpName());

			} else {

				servicePackageId = servicePackageRepository.createAtp(
						intent.getAtpName(),
						networkId,
						null,
						charge,
						intent.getValidity(),
						intent.getValidity());

				log.info(
						"ATP CREATED. servicePackageId={}, atpName={}",
						servicePackageId,
						intent.getAtpName());
			}

		} else {

			servicePackageId = servicePackageRepository.createAtp(
					null,
					networkId,
					null,
					charge,
					intent.getValidity(),
					intent.getValidity());

			log.info(
					"ATP CREATED without name. servicePackageId={}",
					servicePackageId);
		}

		/*
		 * Collect service types from benefits
		 * Example: VOICE, SMS, DATA
		 */
		List<String> serviceTypes = intent.getBenefits()
				.stream()
				.map(Benefit::getType)
				.filter(type -> type != null && !type.isBlank())
				.distinct()
				.toList();

		/*
		 * Clone default service plans and map them to ATP
		 */
		servicePlanCloneService.createServicePlansAndMappings(
				serviceTypes,
				servicePackageId,
				networkId);

		log.info(
				"Service plans cloned and mapped. servicePackageId={}, serviceTypes={}",
				servicePackageId,
				serviceTypes);

		/*
		 * Map Bundle -> ATP
		 */
		servicePackageRepository.mapBundleToAtp(
				servicePackageId,
				bundleId,
				networkId);

		log.info(
				"Bundle mapped to ATP. servicePackageId={}, bundleId={}",
				servicePackageId,
				bundleId);

		log.info(
				"ATP orchestration completed. servicePackageId={}, bundleId={}, bucketIds={}, serviceTypes={}",
				servicePackageId,
				bundleId,
				bucketIds,
				serviceTypes);

		return new AtpResult(
				servicePackageId,
				bundleId,
				bucketIds);
	}

	public record AtpResult(
			Long servicePackageId,
			Long bundleId,
			List<String> bucketIds) {
	}
}