package com.xius.librarybuilder.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.xius.librarybuilder.dto.BundleRequest;
import com.xius.librarybuilder.dto.SimRange;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class BundleRepository {

    private static final Logger log = LoggerFactory.getLogger(BundleRepository.class);

    private final JdbcTemplate jdbcTemplate;

    public Long getNextBundleSequence() {

        Long maxId = jdbcTemplate.queryForObject("""
                SELECT NVL(MAX(BUNDLE_ID), 0)
                FROM BNDL_MT_BUNDLE
                """, Long.class);

        Long nextId = maxId + 1;

        log.info("Generated bundleId from table max. maxId={}, bundleId={}", maxId, nextId);

        return nextId;
    }

    public Optional<Long> findExistingBundle(List<String> bucketIds, Long networkId) {

        if (bucketIds == null || bucketIds.isEmpty()) {
            return Optional.empty();
        }

        String placeholders = String.join(",", java.util.Collections.nCopies(bucketIds.size(), "?"));

        String sql = """
                SELECT BUNDLE_ID
                FROM CS_BNDL_MT_BNDL_BUCKET_MAP
                WHERE NETWORK_ID = ?
                GROUP BY BUNDLE_ID
                HAVING COUNT(DISTINCT BUCKET_ID) = ?
                   AND COUNT(DISTINCT CASE WHEN BUCKET_ID IN (%s) THEN BUCKET_ID END) = ?
                """.formatted(placeholders);

        List<Object> params = new ArrayList<>();
        params.add(networkId);
        params.add(bucketIds.size());
        params.addAll(bucketIds);
        params.add(bucketIds.size());

        List<Long> result = jdbcTemplate.query(
                sql,
                params.toArray(),
                (rs, n) -> rs.getLong("BUNDLE_ID")
        );

        return result.stream().findFirst();
    }

    public void createBundle(Long bundleId, BundleRequest request) {

        String activationType = mapNotificationType(request.getActivationNotificationType());
        String expiryType = mapNotificationType(request.getExpiryNotificationType());

        log.info("Creating bundle. bundleId={}, bundleName={}, networkId={}, activationType={}, expiryType={}",
                bundleId,
                request.getBundleName(),
                request.getNetworkId(),
                activationType,
                expiryType);

        jdbcTemplate.update("""
                INSERT INTO BNDL_MT_BUNDLE
                (
                    BUNDLE_ID,
                    BUNDLE_NAME,
                    BUNDLE_STATUS,
                    STATUS_DATE,
                    CREATED_DATE,
                    CREATED_BY,
                    NETWORK_ID,
                    IMMEDIATE_BENEFIT,
                    DISPLAY_FOR_IVR_BAL_ENQ_YN,
                    DEFAULT_BUNDLE_YN,
                    DISPLAY_FOR_USSD_BAL_ENQ_YN,
                    TPPKG_ALL_Y_N,
                    VALID_FROM,
                    VALID_UPTO,
                    ACTIVATION_NOTIFICATION_TYPE,
                    EXPIRY_NOTIFICATION_TYPE,
                    EXPIRY_NOTIFICATION_THRESHOLD,
                    PLAN_EXP_NOTIF_THRESHOLD_HRS,
                    ZONE_BASED_VIP_PLAN_FLAG_YN
                )
                VALUES
                (
                    ?,
                    UPPER(?),
                    'CR',
                    SYSDATE,
                    SYSDATE,
                    ?,
                    ?,
                    ?,
                    'Y',
                    'Y',
                    'Y',
                    'Y',
                    TO_DATE(?, 'MM/DD/YYYY'),
                    TO_DATE(?, 'MM/DD/YYYY'),
                    ?,
                    ?,
                    ?,
                    ?,
                    ?
                )
                """,
                bundleId,
                request.getBundleName(),
                request.getCreatedBy(),
                request.getNetworkId(),
                request.getImmediateFlag() != null ? request.getImmediateFlag() : "N",
                request.getValidFrom(),
                request.getValidTo(),
                activationType,
                expiryType,
                request.getExpiryNotificationThreshold(),
                request.getPlanExpNotifThresholdHrs(),
                request.getZoneBasedVipPlanFlagYn() != null ? request.getZoneBasedVipPlanFlagYn() : "N");

        log.info("BUNDLE CREATED -> bundleId={}", bundleId);
    }

    public void createBucketMappings(Long bundleId, List<String> bucketIds, Long networkId) {

        log.info("Creating bundle-bucket mappings. bundleId={}, count={}", bundleId, bucketIds.size());

        for (String bucketId : bucketIds) {
            jdbcTemplate.update("""
                    INSERT INTO CS_BNDL_MT_BNDL_BUCKET_MAP
                    (BUNDLE_ID, BUCKET_ID, NETWORK_ID)
                    VALUES (?, ?, ?)
                    """,
                    bundleId,
                    bucketId,
                    networkId);
        }
    }

    public void createSimRanges(Long bundleId, List<SimRange> simRanges, Long networkId, String simImsiFlag) {

        if (simRanges == null || simRanges.isEmpty()) {
            return;
        }

        for (SimRange range : simRanges) {
            jdbcTemplate.update("""
                    INSERT INTO BNDL_MT_SIM_IMSI_RANGES
                    (
                        BUNDLE_ID,
                        INCLUDE_EXCLUDE_FLAG,
                        SIM_OR_IMSI_FLAG,
                        RANGE_FROM,
                        RANGE_TO,
                        NETWORK_ID
                    )
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    bundleId,
                    range.getIncludeExcludeFlag(),
                    simImsiFlag,
                    range.getRangeFrom(),
                    range.getRangeTo(),
                    networkId);
        }
    }

    private String mapNotificationType(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String v = value.trim().toUpperCase();

        if ("SMS".equals(v)) {
            return "S";
        }

        if ("EMAIL".equals(v)) {
            return "E";
        }

        if ("NONE".equals(v)) {
            return "N";
        }

        return v.substring(0, 1);
    }
}