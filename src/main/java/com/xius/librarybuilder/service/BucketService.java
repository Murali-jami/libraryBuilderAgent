package com.xius.librarybuilder.service;

import java.math.BigDecimal;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.config.BucketProperties;
import com.xius.librarybuilder.dto.BucketRequest;
import com.xius.librarybuilder.model.Benefit;
import com.xius.librarybuilder.repository.BucketRepository;
import com.xius.librarybuilder.repository.UsageTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BucketService {

	private final BucketRepository bucketRepository;
	private final UsageTypeRepository usageTypeRepository;
	private final BucketProperties bucketProperties;

	public String resolveOrCreateBucket(Benefit benefit) {

		log.info("Bucket resolve started. benefitType={}, quantity={}, unit={}, unlimited={}", benefit.getType(),
				benefit.getQuantity(), benefit.getUnit(), benefit.getUnlimited());

		BucketRequest request = buildRequest(benefit);

		validateRequest(request);

		String bucketId = bucketRepository.resolveOrCreateBucket(request);

		log.info("Bucket resolve completed. bucketId={}, bucketName={}, networkId={}", bucketId,
				request.getBucketName(), request.getNetworkId());

		return bucketId;
	}

	private BucketRequest buildRequest(Benefit benefit) {

		Long usageType = calculateUsageType(benefit.getType());

		BucketRequest request = new BucketRequest();

		boolean unlimited = Boolean.TRUE.equals(benefit.getUnlimited());

		// AI Intent Values
		request.setBalanceCategory(benefit.getType());

		request.setBucketUnitValue(unlimited ? BigDecimal.ZERO : BigDecimal.valueOf(benefit.getQuantity()));

		request.setUnlimitedUsageYn(unlimited ? "Y" : "N");

		// Generated Values
		request.setBucketName(generateBucketName(benefit, unlimited));

		request.setUsageType(usageType);

		request.setBucketUnitType(mapUnitType(benefit));

		// Default Values from application.properties
		request.setBucketType(bucketProperties.getBucketType());

		request.setValidityPeriodDays(bucketProperties.getValidity());

		request.setIterativeBucketYn(bucketProperties.getIterativeBucketYn());

		request.setIterativeCounts(bucketProperties.getIterativeCounts());

		request.setRollOverYn(bucketProperties.getRollOverYn());

		request.setExtendValidityYn(bucketProperties.getExtendValidityYn());

		request.setCreatedBy(bucketProperties.getCreatedBy());

		request.setNetworkId(bucketProperties.getNetworkId());

		request.setDayType(bucketProperties.getDayType());

		return request;
	}

	private Long calculateUsageType(String balanceCategory) {

		List<Long> usageBinaryIds = usageTypeRepository.findUsageBinaryIdsByBalanceCategory(balanceCategory);

		if (usageBinaryIds.isEmpty()) {

			throw new RuntimeException("No usage types configured for " + balanceCategory);
		}

		return usageBinaryIds.stream().reduce(0L, Long::sum);
	}

	private String generateBucketName(Benefit benefit, boolean unlimited) {

		if (unlimited) {
			return benefit.getType() + "_UNLIMITED";
		}

		return benefit.getType() + "_" + benefit.getQuantity() + "_" + benefit.getUnit();
	}

	private String mapUnitType(Benefit benefit) {

		String usageType = benefit.getType();

		if ("DATA".equalsIgnoreCase(usageType)) {

			return "BYT";
		}

		if ("SMS".equalsIgnoreCase(usageType)) {

			return "MSG";
		}

		if ("VOICE".equalsIgnoreCase(usageType)) {

			return "SEC";
		}

		return benefit.getUnit() != null ? benefit.getUnit() : bucketProperties.getUnitType();
	}

	private void validateRequest(BucketRequest request) {

		validateBalanceCategory(request);

		validateBucketUnitValue(request);

		validateBucketUnitType(request);

		validateIterativeBucket(request);

		validateRollOver(request);

		validateExtendValidity(request);
	}

	private void validateBalanceCategory(BucketRequest request) {

		List<String> validCategories = List.of("SMS", "MMS", "VOICE", "DATA", "GLOBAL", "VOICE_SMS");

		if (!validCategories.contains(request.getBalanceCategory().toUpperCase())) {

			throw new RuntimeException("Invalid balance category");
		}
	}

	// FIX #1 (cont.): skip the >0 check for unlimited buckets, since we now
	// deliberately set BucketUnitValue to ZERO for them.
	private void validateBucketUnitValue(BucketRequest request) {

		if ("Y".equalsIgnoreCase(request.getUnlimitedUsageYn())) {
			return;
		}

		if (request.getBucketUnitValue().compareTo(BigDecimal.ZERO) <= 0) {

			throw new RuntimeException("Bucket unit value must be greater than zero");
		}
	}

	private void validateBucketUnitType(BucketRequest request) {

		String category = request.getBalanceCategory().toUpperCase();

		String unitType = request.getBucketUnitType().toUpperCase();

		if ("VOICE".equals(category) && !List.of("SEC", "AMT", "CALLS").contains(unitType)) {

			throw new RuntimeException("Invalid unit type for VOICE");
		}

		if (List.of("SMS", "MMS").contains(category) && !List.of("MSG", "AMT").contains(unitType)) {

			throw new RuntimeException("Invalid unit type for SMS/MMS");
		}

		if ("DATA".equals(category) && !List.of("BYT", "AMT").contains(unitType)) {

			throw new RuntimeException("Invalid unit type for DATA");
		}

		if ("GLOBAL".equals(category) && !"AMT".equals(unitType)) {

			throw new RuntimeException("Invalid unit type for GLOBAL");
		}
	}

	private void validateIterativeBucket(BucketRequest request) {

		if ("Y".equalsIgnoreCase(request.getIterativeBucketYn()) && request.getIterativeCounts() == 0) {

			throw new RuntimeException("Iterative count must be greater than zero");
		}

		if ("N".equalsIgnoreCase(request.getIterativeBucketYn()) && request.getIterativeCounts() > 0) {

			throw new RuntimeException("Iterative count must be zero");
		}
	}

	private void validateRollOver(BucketRequest request) {

		if (!List.of("Y", "N").contains(request.getRollOverYn().toUpperCase())) {

			throw new RuntimeException("Roll over must be Y or N");
		}
	}

	private void validateExtendValidity(BucketRequest request) {

		if (!List.of("Y", "N").contains(request.getExtendValidityYn().toUpperCase())) {

			throw new RuntimeException("Extend validity must be Y or N");
		}
	}
}