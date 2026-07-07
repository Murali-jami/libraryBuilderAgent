package com.xius.librarybuilder.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.xius.librarybuilder.model.Benefit;
import com.xius.librarybuilder.model.ParsedIntent;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TariffPackageRepository {

	private static final Logger log = LoggerFactory.getLogger(TariffPackageRepository.class);

	private final JdbcTemplate jdbcTemplate;

	// ── Reuse: find TP by name (unique index UK_TARPKG_NAME_NW_ID) ───────────
	public Optional<Long> findExistingTariffPackage(Long networkId, String name) {

		log.debug("Checking existing tariff package. networkId={}, name={}", networkId, name);

		List<Long> ids = jdbcTemplate.query("""
				SELECT TARIFF_PACKAGE_ID FROM CS_RAT_TARIFF_PACKAGE
				WHERE NETWORK_ID = ? AND UPPER(TARIFF_PACKAGE_DESC) = UPPER(?)
				""", (rs, n) -> rs.getLong("TARIFF_PACKAGE_ID"), networkId, name);

		Optional<Long> result = ids.stream().findFirst();

		if (result.isPresent()) {
			log.info("TARIFF_PACKAGE REUSED -> tariffPackageId={}", result.get());
		} else {
			log.debug("No existing tariff package found. Will create new.");
		}

		return result;
	}

	// ── Create Tariff Package: CS_RAT_TARIFF_PACKAGE DDL ─────────────────────
	public Long createTariffPackage(ParsedIntent intent) {

		Long networkId = intent.getNetworkId() != null ? intent.getNetworkId() : 16L;
		String name = intent.getTariffPackageName();

		// Reuse check
		if (name != null) {
			Optional<Long> existing = findExistingTariffPackage(networkId, name);
			if (existing.isPresent())
				return existing.get();
		}

		Long tariffPackageId = getNextTariffPackageSequence();

		log.info("Creating tariff package. tariffPackageId={}, name={}, networkId={}", tariffPackageId, name,
				networkId);

		// Columns from CS_RAT_TARIFF_PACKAGE DDL:
		// TARIFF_PACKAGE_ID, TARIFF_PACKAGE_DESC, NETWORK_ID,
		// END_DATE, PUBLICITY_ID, CHARGE_ID, LAST_MODIFIED_DATE,
		// DISCOUNT_ON_RENTAL_YN, PACKAGE_TYPE, GRACE_ONE_PERIOD,
		// GRACE_TWO_PERIOD, EXPIRY_PERIOD, SUBSCRIBER_CATEGORY_ID,
		// DEFAULT_TARIFF_PACKAGE_YN, IS_CORPORATE_YN, TARIFF_PACK_CATEGORY
		jdbcTemplate.update("""
				INSERT INTO CS_RAT_TARIFF_PACKAGE
				(
				    TARIFF_PACKAGE_ID,
				    TARIFF_PACKAGE_DESC,
				    NETWORK_ID,
				    END_DATE,
				    PUBLICITY_ID,
				    CHARGE_ID,
				    LAST_MODIFIED_DATE,
				    DISCOUNT_ON_RENTAL_YN,
				    PACKAGE_TYPE,
				    GRACE_ONE_PERIOD,
				    GRACE_TWO_PERIOD,
				    EXPIRY_PERIOD,
				    SUBSCRIBER_CATEGORY_ID,
				    DEFAULT_TARIFF_PACKAGE_YN,
				    IS_CORPORATE_YN,
				    TARIFF_PACK_CATEGORY
				)
				VALUES
				(
				    ?, UPPER(?), ?,
				    ?, ?, ?, SYSDATE,
				    'N', 'GENERAL', 0, 0, 0, 1,
				    'N', 'N', 'GENERAL'
				)
				""", tariffPackageId, name != null ? name : "TP_" + tariffPackageId, networkId,
				java.sql.Date.valueOf(LocalDate.now().plusYears(10)), "",
				intent.getCharge() != null ? String.valueOf(intent.getCharge()) : "0");

		log.info("TARIFF_PACKAGE CREATED -> tariffPackageId={}, name={}", tariffPackageId, name);
		return tariffPackageId;
	}

	// ── Map Service Plan to Tariff Package: CS_RAT_TARIFF_SERVICE_PACK_MAP ───
	public void mapServicePlanToTariffPackage(Long networkId, Long tariffPackageId, Long servicePlanId,
			String tariffPlanType, String chargeId, Integer priority) {

		log.info("Mapping servicePlanId={} as type={} to tariffPackageId={}", servicePlanId, tariffPlanType,
				tariffPackageId);

		jdbcTemplate.update("""
				INSERT INTO CS_RAT_TARIFF_SERVICE_PACK_MAP
				(
				    TARIFF_PACKAGE_ID,
				    SERVICE_PACKAGE_ID,
				    NETWORK_ID,
				    TARIFF_PLAN_TYPE,
				    CHARGE_ID,
				    EFFECTIVE_START_OFFSET,
				    SERVICE_DURATION,
				    PRIORITY,
				    CREATED_OR_MODIFIED_DATE
				)
				VALUES (?, ?, ?, ?, ?, 0, 0, ?, SYSDATE)
				""", tariffPackageId, servicePlanId, networkId, tariffPlanType, chargeId, priority);

		log.info("Service plan mapped to tariff package. servicePlanId={}", servicePlanId);
	}

	// ── Sequences ─────────────────────────────────────────────────────────────
	private Long getNextTariffPackageSequence() {
		try {
			return jdbcTemplate.queryForObject("SELECT seq_tariff_pack_id.NEXTVAL FROM DUAL", Long.class);
		} catch (Exception e) {
			log.warn("Sequence not found, falling back to MAX+1");
			return jdbcTemplate.queryForObject(
					"SELECT NVL(MAX(TARIFF_PACKAGE_ID), 3000) + 1 FROM CS_RAT_TARIFF_PACKAGE", Long.class);
		}
	}
}