package com.xius.librarybuilder.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@RequiredArgsConstructor
@Slf4j
public class PeriodicChargeRepository {

    private final JdbcTemplate jdbcTemplate;

    public Optional<String> findExistingPeriodicCharge(Long networkId, BigDecimal charge) {

        List<String> ids = jdbcTemplate.query("""
                SELECT CHARGE_ID
                FROM CS_RAT_PERIODIC_CHARGE_INFO
                WHERE NETWORK_ID = ?
                  AND RENTAL_FEE = ?
                FETCH FIRST 1 ROWS ONLY
                """,
                (rs, rowNum) -> rs.getString("CHARGE_ID"),
                networkId,
                charge);

        return ids.stream().findFirst();
    }

    public String createPeriodicCharge(Long networkId, BigDecimal charge, Integer validityDays, String createdBy) {

        Optional<String> existing = findExistingPeriodicCharge(networkId, charge);

        if (existing.isPresent()) {
            log.info("PERIODIC CHARGE REUSED -> chargeId={}", existing.get());
            return existing.get();
        }

        String chargeId = getNextAvailableChargeId(networkId);

        try {
            jdbcTemplate.update("""
                    INSERT INTO CS_RAT_PERIODIC_CHARGE_INFO
                    (
                        CHARGE_ID,
                        CHARGE_DESC,
                        NETWORK_ID,
                        SERVICE_TYPE,
                        RENTAL_TYPE,
                        RENTAL_PERIOD,
                        ACTIVATION_FEE,
                        RENTAL_FEE,
                        AUTO_RENEWAL,
                        CREATED_BY,
                        CREATED_DATE
                    )
                    VALUES
                    (
                        ?,
                        ?,
                        ?,
                        1,
                        'DAYS',
                        ?,
                        0,
                        ?,
                        'Y',
                        ?,
                        SYSDATE
                    )
                    """,
                    chargeId,
                    "AI PERIODIC CHARGE " + chargeId,
                    networkId,
                    validityDays != null ? validityDays : 30,
                    charge != null ? charge : BigDecimal.ZERO,
                    createdBy != null ? createdBy : "AI_AGENT");

            log.info("PERIODIC CHARGE CREATED -> chargeId={}", chargeId);
            return chargeId;

        } catch (DuplicateKeyException ex) {

            log.warn("Duplicate periodic charge key. Rechecking existing charge. networkId={}, chargeId={}, charge={}",
                    networkId, chargeId, charge);

            Optional<String> reused = findExistingPeriodicCharge(networkId, charge);

            if (reused.isPresent()) {
                log.info("PERIODIC CHARGE REUSED after duplicate -> chargeId={}", reused.get());
                return reused.get();
            }

            throw ex;
        }
    }

    private String getNextAvailableChargeId(Long networkId) {

        int attempts = 0;

        while (attempts < 1000) {

            Integer nextNo = jdbcTemplate.queryForObject("""
                    SELECT NVL(MAX(TO_NUMBER(REGEXP_SUBSTR(CHARGE_ID, '[0-9]+$'))), 0) + 1
                    FROM CS_RAT_PERIODIC_CHARGE_INFO
                    WHERE NETWORK_ID = ?
                      AND REGEXP_LIKE(CHARGE_ID, '^CHG_[0-9]+$')
                    """,
                    Integer.class,
                    networkId);

            String chargeId = "CHG_" + nextNo;

            if (!chargeIdExists(networkId, chargeId)) {
                log.info("Generated available chargeId={}", chargeId);
                return chargeId;
            }

            attempts++;

            log.warn("Generated chargeId already exists. Retrying. networkId={}, chargeId={}",
                    networkId, chargeId);
        }

        throw new RuntimeException("Unable to generate unique chargeId for networkId=" + networkId);
    }

    private boolean chargeIdExists(Long networkId, String chargeId) {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM CS_RAT_PERIODIC_CHARGE_INFO
                WHERE NETWORK_ID = ?
                  AND CHARGE_ID = ?
                """,
                Integer.class,
                networkId,
                chargeId);

        return count != null && count > 0;
    }
}