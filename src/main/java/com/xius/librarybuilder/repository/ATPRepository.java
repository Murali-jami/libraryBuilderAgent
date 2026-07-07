package com.xius.librarybuilder.repository;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.xius.librarybuilder.model.ParsedIntent;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ATPRepository {

    private static final Logger log = LoggerFactory.getLogger(ATPRepository.class);

    private final JdbcTemplate jdbcTemplate;

    // ── Reuse: find ATP by name ───────────────────────────────────────────────
    // ATP is stored as a row in CS_RAT_SERVICE_PLANS (unique index UK_SVC_PLAN_NW_ID)
    public Optional<Long> findExistingAtp(Long networkId, String atpName) {

        log.debug("Checking existing ATP. networkId={}, atpName={}", networkId, atpName);

        List<Long> ids = jdbcTemplate.query("""
                SELECT SERVICE_PLAN_ID FROM CS_RAT_SERVICE_PLANS
                WHERE NETWORK_ID = ? AND UPPER(SERVICE_PLAN_DESC) = UPPER(?)
                """,
                (rs, n) -> rs.getLong("SERVICE_PLAN_ID"),
                networkId, atpName);

        Optional<Long> result = ids.stream().findFirst();

        if (result.isPresent()) {
            log.info("ATP REUSED -> atpId={}", result.get());
        } else {
            log.debug("No existing ATP found. Will create new.");
        }

        return result;
    }

    // ── Create: uses CS_RAT_SERVICE_PLANS DDL columns ────────────────────────
    public Long createATP(ParsedIntent intent, Long bundleId) {

        Long networkId = intent.getNetworkId() != null ? intent.getNetworkId() : 16L;

        // Reuse check
        if (intent.getAtpName() != null) {
            Optional<Long> existing = findExistingAtp(networkId, intent.getAtpName());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Long atpId = getNextAtpSequence();

        log.info("Creating ATP. atpId={}, atpName={}, bundleId={}, networkId={}",
                atpId, intent.getAtpName(), bundleId, networkId);

        // Columns from CS_RAT_SERVICE_PLANS DDL
        jdbcTemplate.update("""
                INSERT INTO CS_RAT_SERVICE_PLANS
                (
                    NETWORK_ID,
                    SERVICE_PLAN_ID,
                    SERVICE_PLAN_DESC,
                    SERVICE_PLAN_TYPE,
                    TYPE_OF_SERVICE,
                    PRIORITY,
                    LIMITED_HOURS_YN,
                    ALLOW_MTC,
                    ALLOW_MOC,
                    ALLOW_NLD_MO,
                    ALLOW_ILD_MO,
                    ALLOW_DATA,
                    LIMITED_NETWORKS_YN,
                    BNDL_WITH_SP_YN,
                    BUNDLE_ID,
                    CREATED_DATE,
                    CREATED_BY,
                    STATUS,
                    GROUPS_ALLOWED,
                    RENTAL_DEDUCTION_IN_GRACE
                )
                VALUES
                (
                    ?, ?, UPPER(?), 'Y', 1, 1, 'N',
                    'Y', 'Y', 'N', 'N', 'N', 'N',
                    CASE WHEN ? IS NULL THEN 'N' ELSE 'Y' END,
                    ?,
                    SYSDATE, ?, 'CR', 'NO', 'N'
                )
                """,
                networkId,
                atpId,
                intent.getAtpName() != null ? intent.getAtpName() : "ATP_" + atpId,
                bundleId,
                bundleId != null ? String.valueOf(bundleId) : null,
                "AI_AGENT");

        log.info("ATP CREATED -> atpId={}, atpName={}", atpId, intent.getAtpName());
        return atpId;
    }

    private Long getNextAtpSequence() {
        try {
            return jdbcTemplate.queryForObject("SELECT seq_service_plan_id.NEXTVAL FROM DUAL", Long.class);
        } catch (Exception e) {
            log.warn("Sequence not found, falling back to MAX+1");
            return jdbcTemplate.queryForObject(
                    "SELECT NVL(MAX(SERVICE_PLAN_ID), 1000) + 1 FROM CS_RAT_SERVICE_PLANS", Long.class);
        }
    }
}