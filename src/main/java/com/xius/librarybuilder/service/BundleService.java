package com.xius.librarybuilder.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.config.BundleProperties;
import com.xius.librarybuilder.dto.BundleRequest;
import com.xius.librarybuilder.dto.SimRange;
import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.repository.BundleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BundleService {

	private final BundleRepository bundleRepository;

	private final BundleProperties bundleProperties;

	private String bundleId;

	public Long resolveOrCreateBundle(ParsedIntent intent, List<String> bucketIds) {

		log.info("Bundle resolve started. intentBundleName={}, intentNetworkId={}, bucketIds={}",
				intent.getBundleName(), intent.getNetworkId(), bucketIds);

		BundleRequest request = buildRequest(intent);

		log.debug(
				"Bundle request built. bundleName={}, networkId={}, validFrom={}, validTo={}, createdBy={}, immediateFlag={}, simImsiFlag={}, activationNotificationType={}, expiryNotificationType={}, expiryNotificationThreshold={}, planExpNotifThresholdHrs={}, zoneBasedVipPlanFlagYn={}, simRanges={}",
				request.getBundleName(), request.getNetworkId(), request.getValidFrom(), request.getValidTo(),
				request.getCreatedBy(), request.getImmediateFlag(), request.getSimImsiFlag(),
				request.getActivationNotificationType(), request.getExpiryNotificationType(),
				request.getExpiryNotificationThreshold(), request.getPlanExpNotifThresholdHrs(),
				request.getZoneBasedVipPlanFlagYn(), request.getSimRanges());

		validateRequest(request, bucketIds);

		log.info("Checking bundle in DB. networkId={}, bucketIds={}", request.getNetworkId(), bucketIds);

		Optional<Long> existingBundle = bundleRepository.findExistingBundle(bucketIds, request.getNetworkId());

		if (existingBundle.isPresent()) {

			log.info("Bundle REUSED from DB. bundleId={}, bundleName={}, networkId={}, mappedBucketIds={}",
					existingBundle.get(), request.getBundleName(), request.getNetworkId(), bucketIds);

			return existingBundle.get();
		}

		Long bundleId = bundleRepository.getNextBundleSequence();

		log.info(
				"Bundle not found in DB. Creating new bundle. bundleId={}, bundleName={}, networkId={}, validFrom={}, validTo={}, createdBy={}, activationNotificationType={}, expiryNotificationType={}, expiryNotificationThreshold={}, planExpNotifThresholdHrs={}, zoneBasedVipPlanFlagYn={}",
				bundleId, request.getBundleName(), request.getNetworkId(), request.getValidFrom(), request.getValidTo(),
				request.getCreatedBy(), request.getActivationNotificationType(), request.getExpiryNotificationType(),
				request.getExpiryNotificationThreshold(), request.getPlanExpNotifThresholdHrs(),
				request.getZoneBasedVipPlanFlagYn());

		bundleRepository.createBundle(bundleId, request);

		log.info("Creating bundle-bucket mapping. bundleId={}, bucketIds={}, networkId={}", bundleId, bucketIds,
				request.getNetworkId());

		bundleRepository.createBucketMappings(bundleId, bucketIds, request.getNetworkId());

		log.info("Creating SIM/IMSI ranges. bundleId={}, simImsiFlag={}, simRanges={}, networkId={}", bundleId,
				request.getSimImsiFlag(), request.getSimRanges(), request.getNetworkId());

		bundleRepository.createSimRanges(bundleId, request.getSimRanges(), request.getNetworkId(),
				request.getSimImsiFlag());

		log.info("Bundle CREATED successfully. bundleId={}, bundleName={}, mappedBucketIds={}", bundleId,
				request.getBundleName(), bucketIds);

		return bundleId;
	}

	private BundleRequest buildRequest(ParsedIntent intent) {

		BundleRequest request = new BundleRequest();

		request.setBundleName(intent.getBundleName() != null ? intent.getBundleName() : generateBundleName());

		request.setNetworkId(bundleProperties.getNetworkId());

		request.setCreatedBy(bundleProperties.getCreatedBy());

		request.setImmediateFlag(bundleProperties.getImmediateFlag());

		// request.setSimImsiFlag(
		// 		intent.getSimImsiFlag() != null ? intent.getSimImsiFlag() : bundleProperties.getSimImsiFlag());

		// request.setActivationNotificationType(
		// 		intent.getActivationNotificationType() != null ? intent.getActivationNotificationType()
		// 				: bundleProperties.getActivationNotificationType());

		// request.setExpiryNotificationType(
		// 		intent.getExpiryNotificationType() != null ? intent.getExpiryNotificationType()
		// 				: bundleProperties.getExpiryNotificationType());

		// request.setExpiryNotificationThreshold(
		// 		intent.getExpiryNotificationThreshold() != null ? intent.getExpiryNotificationThreshold()
		// 				: bundleProperties.getExpiryNotificationThreshold());

		// request.setPlanExpNotifThresholdHrs(
		// 		intent.getPlanExpNotifThresholdHrs() != null ? intent.getPlanExpNotifThresholdHrs()
		// 				: bundleProperties.getPlanExpNotifThresholdHrs());

		// request.setZoneBasedVipPlanFlagYn(
		// 		intent.getZoneBasedVipPlanFlagYn() != null ? intent.getZoneBasedVipPlanFlagYn()
		// 				: bundleProperties.getZoneBasedVipPlanFlagYn());

		Integer validity = intent.getValidity() != null ? intent.getValidity() : bundleProperties.getValidityDays();

		LocalDate today = LocalDate.now();

		request.setValidFrom(today.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

		request.setValidTo(today.plusDays(validity).format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

		request.setSimRanges(resolveSimRanges(intent));

		return request;
	}

	private List<SimRange> resolveSimRanges(ParsedIntent intent) {

		// if (intent.getSimRanges() != null && !intent.getSimRanges().isEmpty()) {

		// 	return intent.getSimRanges();
		// }

		SimRange range = new SimRange();

		range.setIncludeExcludeFlag(bundleProperties.getIncludeExcludeFlag());

		range.setRangeFrom(Long.valueOf(bundleProperties.getRangeFrom()));

		range.setRangeTo(Long.valueOf(bundleProperties.getRangeTo()));

		return List.of(range);
	}

	private String generateBundleName() {

		return "BUND_" + bundleId;
	
	}

	private void validateRequest(BundleRequest request, List<String> bucketIds) {

		validateBundleName(request);

		validateNetworkId(request);

		validateSimFlag(request);

		validateSimRanges(request);

		validateBucketIds(bucketIds);
	}

	private void validateBundleName(BundleRequest request) {

		if (request.getBundleName() == null || request.getBundleName().isBlank()) {

			throw new RuntimeException("Bundle name required");
		}
	}

	private void validateNetworkId(BundleRequest request) {

		if (request.getNetworkId() == null) {

			throw new RuntimeException("Network id required");
		}
	}

	private void validateSimFlag(BundleRequest request) {

		if (!List.of("S", "I").contains(request.getSimImsiFlag().toUpperCase())) {

			throw new RuntimeException("SIM/IMSI flag must be S or I");
		}
	}

	private void validateSimRanges(BundleRequest request) {

		if (request.getSimRanges() == null || request.getSimRanges().isEmpty()) {

			throw new RuntimeException("At least one SIM range required");
		}

		for (SimRange range : request.getSimRanges()) {

			if (!List.of("I", "E").contains(range.getIncludeExcludeFlag().toUpperCase())) {

				throw new RuntimeException("Include/Exclude flag must be I or E");
			}

			if (range.getRangeFrom().compareTo(range.getRangeTo()) > 0) {

				throw new RuntimeException("Range From cannot be greater than Range To");
			}
		}
	}

	private void validateBucketIds(List<String> bucketIds) {

		if (bucketIds == null || bucketIds.isEmpty()) {

			throw new RuntimeException("At least one bucket required");
		}
	}
}