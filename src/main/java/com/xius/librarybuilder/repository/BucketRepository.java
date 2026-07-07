package com.xius.librarybuilder.repository;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.xius.librarybuilder.dto.BucketRequest;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class BucketRepository {

	private static final Logger log = LoggerFactory.getLogger(BucketRepository.class);

	private final JdbcTemplate jdbcTemplate;

	public String resolveOrCreateBucket(BucketRequest request) {

		Optional<String> existingBucket = findExistingBucket(request);

		if (existingBucket.isPresent()) {
			return existingBucket.get();
		}

		String bucketId = getNextBucketId(request.getBucketType());

		try {
			createBucket(bucketId, request);
			return bucketId;
		} catch (DuplicateKeyException ex) {

			log.warn("Duplicate key while creating bucket. Rechecking bucket for reuse. bucketName={}, networkId={}",
					request.getBucketName(), request.getNetworkId());

			Optional<String> reusedBucket = findExistingBucket(request);

			if (reusedBucket.isPresent()) {
				return reusedBucket.get();
			}

			throw ex;
		}
	}

	public Optional<String> findExistingBucket(BucketRequest request) {

		List<String> byName = jdbcTemplate.query("""
				SELECT BUCKET_ID
				FROM BNDL_MT_BUCKETS
				WHERE NETWORK_ID = ?
				  AND UPPER(BUCKET_NAME) = UPPER(?)
				  FETCH FIRST 1 ROWS ONLY
				""", (rs, n) -> rs.getString("BUCKET_ID"), request.getNetworkId(), request.getBucketName());

		if (!byName.isEmpty()) {
			log.info("BUCKET REUSED by name. bucketId={}", byName.get(0));
			return Optional.of(byName.get(0));
		}

		List<String> byConfig = jdbcTemplate.query("""
				SELECT BUCKET_ID
				FROM BNDL_MT_BUCKETS
				WHERE NETWORK_ID = ?
				  AND UPPER(BALANCE_CATEGORY) = UPPER(?)
				  AND USAGE_TYPE = ?
				  AND BUCKET_UNIT_VALUE = ?
				  AND UPPER(BUCKET_UNIT_TYPE) = UPPER(?)
				  AND UPPER(UNLIMITED_USAGE_YN) = UPPER(?)
				  FETCH FIRST 1 ROWS ONLY
				""", (rs, n) -> rs.getString("BUCKET_ID"), request.getNetworkId(), request.getBalanceCategory(),
				request.getUsageType(), request.getBucketUnitValue(), request.getBucketUnitType(),
				request.getUnlimitedUsageYn());

		if (!byConfig.isEmpty()) {
			log.info("BUCKET REUSED by config. bucketId={}", byConfig.get(0));
			return Optional.of(byConfig.get(0));
		}

		log.info("No existing bucket found. New bucket will be created. bucketName={}, networkId={}",
				request.getBucketName(), request.getNetworkId());

		return Optional.empty();
	}

	private String getNextBucketId(String bucketType) {

		String prefix = bucketType != null ? bucketType : "T";

		Long maxId = jdbcTemplate.queryForObject("""
				SELECT NVL(MAX(TO_NUMBER(SUBSTR(BUCKET_ID, 2))), 0)
				FROM BNDL_MT_BUCKETS
				WHERE BUCKET_ID LIKE ?
				  AND REGEXP_LIKE(SUBSTR(BUCKET_ID, 2), '^[0-9]+$')
				""", Long.class, prefix + "%");

		String bucketId = prefix + (maxId + 1);

		log.info("Generated bucketId from table max. prefix={}, maxId={}, bucketId={}", prefix, maxId, bucketId);

		return bucketId;
	}

	public boolean priorityExists(Integer priority, String balanceCategory) {

		if (priority == null) {
			return false;
		}

		Integer count = jdbcTemplate.queryForObject("""
				SELECT COUNT(1)
				FROM BNDL_MT_BUCKETS
				WHERE PRIORITY = ?
				  AND UPPER(BALANCE_CATEGORY) = UPPER(?)
				""", Integer.class, priority, balanceCategory);

		return count != null && count > 0;
	}

	public void createBucket(String bucketId, BucketRequest request) {

		log.info("Creating bucket. bucketId={}, bucketName={}, balanceCategory={}, networkId={}", bucketId,
				request.getBucketName(), request.getBalanceCategory(), request.getNetworkId());

		jdbcTemplate.update("""
				INSERT INTO BNDL_MT_BUCKETS
				(
				    BUCKET_ID, BUCKET_NAME, BALANCE_CATEGORY,
				    USAGE_TYPE, VALIDITY_PERIOD_DAYS, BUCKET_UNIT_VALUE,
				    BUCKET_UNIT_TYPE, ITERATIVE_BUCKET_YN, ITERATIVE_COUNTS,
				    ROLL_OVER_YN, EXTEND_VALIDITY_YN, BUCKET_STATUS,
				    STATUS_DATE, CREATED_DATE, CREATED_BY,
				    NETWORK_ID, PRIORITY, UNLIMITED_USAGE_YN,
				    DAY_TYPE, DURATION, LIMITED_NETWORKS_YN,
				    LIMITED_HOURS
				)
				VALUES
				(
				    ?, UPPER(?), UPPER(?),
				    ?, ?, ?,
				    UPPER(?), ?, ?,
				    ?, ?, 'CR',
				    SYSDATE, SYSDATE, ?,
				    ?, ?, ?,
				    ?, 0, 'N',
				    'N'
				)
				""", bucketId, request.getBucketName(), request.getBalanceCategory(), request.getUsageType(),
				request.getValidityPeriodDays(), request.getBucketUnitValue(), request.getBucketUnitType(),
				request.getIterativeBucketYn(), request.getIterativeCounts(), request.getRollOverYn(),
				request.getExtendValidityYn(), request.getCreatedBy(), request.getNetworkId(), request.getPriority(),
				request.getUnlimitedUsageYn(), request.getDayType() != null ? request.getDayType() : 0);

		log.info("BUCKET CREATED. bucketId={}", bucketId);
	}
}