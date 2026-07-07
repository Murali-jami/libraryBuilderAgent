//package com.xius.librarybuilder.repository;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.dao.DuplicateKeyException;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Repository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Repository
//@RequiredArgsConstructor
//@Slf4j
//public class ServicePackageRepository {
//
//	private final JdbcTemplate jdbcTemplate;
//
////	public Optional<Long> findExistingAtp(Long networkId, String name) {
////
////		List<Long> ids = jdbcTemplate.query("""
////				SELECT SERVICE_PACKAGE_ID
////				FROM CS_RAT_SERVICE_PACKAGE
////				WHERE NETWORK_ID = ?
////				  AND UPPER(SERVICE_PACKAGE_DESC) = UPPER(?)
////				  AND ADD_PACK_YN = 'Y'
////				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), networkId, name);
////
////		return ids.stream().findFirst();
////	}
////	
//	
//	public Optional<Long> findExistingAtp(Long networkId, String name) {
//
//		List<Long> ids = jdbcTemplate.query("""
//				SELECT SERVICE_PACKAGE_ID
//				FROM CS_RAT_SERVICE_PACKAGE
//				WHERE NETWORK_ID = ?
//				  AND UPPER(SERVICE_PACKAGE_DESC) = UPPER(?)
//				  AND ADD_PACK_YN = 'Y'
//				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), networkId, name);
//
//		return ids.stream().findFirst();
//	}
//	
//	
//
//	public Optional<Long> findExistingAtpByPublicityId(String publicityId) {
//
//		List<Long> ids = jdbcTemplate.query("""
//				SELECT SERVICE_PACKAGE_ID
//				FROM CS_RAT_SERVICE_PACKAGE
//				WHERE UPPER(PUBLICITY_ID) = UPPER(?)
//				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), publicityId);
//
//		return ids.stream().findFirst();
//	}
//
//	public Long createAtp(String atpName, Long networkId, BigDecimal rentalAmount,
//			Integer rentalPeriod, Integer serviceDuration) {
//
//		Long servicePackageId = getNextServicePackageId();
//		String name = atpName != null ? atpName : "ATP_" + servicePackageId;
//		String publicityId = resolveUniquePublicityId(name, servicePackageId);
//
//		
//		
//		try {
//		
//		jdbcTemplate.update("""
//				INSERT INTO CS_RAT_SERVICE_PACKAGE
//				(
//				    SERVICE_PACKAGE_ID,
//				    SERVICE_PACKAGE_DESC,
//				    RENTAL_AMOUNT,
//				    ACTIVATION_CHARGE,
//				    NETWORK_ID,
//				    TAX1, TAX2, TAX3,
//				    ADD_PACK_YN,
//				    RENTAL_TYPE,
//				    RENTAL_PERIOD,
//				    ASP_TYPE,
//				    END_DATE,
//				    SERVICE_DURATION,
//				    ATP_CATEGORY,
//				    PUBLICITY_ID,
//				    CHARGE_ON_FIRST_USAGE_YN
//				)
//				VALUES
//				(
//				    ?, ?, ?, 0, ?,
//				    0, 0, 0,
//				    'N', 'DAYS',
//				    ?, 'U',
//				    ?,
//				    ?,
//				    'OT',
//				    ?,
//				    'N'
//				)
//				""", servicePackageId, name, rentalAmount != null ? rentalAmount : BigDecimal.ZERO, networkId,
//			     rentalPeriod != null ? rentalPeriod : 30,
//				java.sql.Date.valueOf(LocalDate.now().plusYears(10)),
//				serviceDuration != null ? serviceDuration : 30, publicityId);
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
//		
////		try {
////			jdbcTemplate.update("""
////					INSERT INTO CS_RAT_SERVICE_PACKAGE
////					(
////					    SERVICE_PACKAGE_ID,
////					    SERVICE_PACKAGE_DESC,
////					    RENTAL_AMOUNT,
////					    ACTIVATION_CHARGE,
////					    NETWORK_ID,
////					    TAX1, TAX2, TAX3,
////					    ADD_PACK_YN,
////					    RENTAL_TYPE,
////					    RENTAL_PERIOD,
////					    ASP_TYPE,
////					    END_DATE,
////					    SERVICE_DURATION,
////					    ATP_CATEGORY,
////					    PUBLICITY_ID,
////					    CHARGE_ON_FIRST_USAGE_YN
////					)
////					VALUES
////					(
////					    ?, ?, ?, 0, ?,
////					    0, 0, 0,
////					    ?, 'N',
////					    'DAYS', ?,
////					    'U',
////					    ?,
////					    ?,
////					    'OT',
////					    ?,
////					    'N'
////					)
////					""", servicePackageId, name, rentalAmount != null ? rentalAmount : BigDecimal.ZERO, networkId,
////				     rentalPeriod != null ? rentalPeriod : 30,
////					java.sql.Date.valueOf(LocalDate.now().plusYears(10)),
////					serviceDuration != null ? serviceDuration : 30, publicityId);
//
//			log.info("ATP CREATED -> servicePackageId={}, name={}", servicePackageId, name);
//			return servicePackageId;
//
//		} catch (DuplicateKeyException e) {
//			Optional<Long> existing = findExistingAtp(networkId, name);
//			if (existing.isPresent()) {
//				log.info("ATP already exists. Reusing servicePackageId={}", existing.get());
//				return existing.get();
//			}
//			throw e;
//		}
//	}
//
//	public void mapServicePlanToAtp(Long servicePackageId, Long servicePlanId, Long networkId) {
//
//		Integer count = jdbcTemplate.queryForObject("""
//				SELECT COUNT(1)
//				FROM CS_RAT_SERVICE_PLAN_PACKAGE
//				WHERE SERVICE_PACKAGE_ID = ?
//				  AND SERVICE_PLAN_ID = ?
//				  AND NETWORK_ID = ?
//				""", Integer.class, servicePackageId, servicePlanId, networkId);
//
//		if (count != null && count > 0) {
//			log.info("Service plan mapping already exists. servicePackageId={}, servicePlanId={}", servicePackageId,
//					servicePlanId);
//			return;
//		}
//
//		jdbcTemplate.update("""
//				INSERT INTO CS_RAT_SERVICE_PLAN_PACKAGE
//				(SERVICE_PACKAGE_ID, SERVICE_PLAN_ID, NETWORK_ID)
//				VALUES (?, ?, ?)
//				""", servicePackageId, servicePlanId, networkId);
//
//		log.info("Service plan mapped to ATP. servicePackageId={}, servicePlanId={}", servicePackageId, servicePlanId);
//	}
//
//	public void mapBundleToAtp(Long atpId, Long bundleId, Long networkId) {
//
//		Integer count = jdbcTemplate.queryForObject("""
//				SELECT COUNT(1)
//				FROM CS_ATP_ACCUMU_BON_DISC_MAP
//				WHERE ATP_ID = ?
//				  AND BUNDLE_OR_DISCOUNT_ID = ?
//				  AND PLAN_TYPE = 'B'
//				  AND NETWORK_ID = ?
//				""", Integer.class, atpId, bundleId, networkId);
//
//		if (count != null && count > 0) {
//			log.info("Bundle already mapped to ATP. atpId={}, bundleId={}", atpId, bundleId);
//			return;
//		}
//
//		jdbcTemplate.update("""
//				INSERT INTO CS_ATP_ACCUMU_BON_DISC_MAP
//				(
//				    ACCUMULATOR_ID,
//				    BUNDLE_OR_DISCOUNT_ID,
//				    ATP_ID,
//				    PLAN_TYPE,
//				    NETWORK_ID
//				)
//				VALUES
//				(
//				    NULL,
//				    ?,
//				    ?,
//				    'B',
//				    ?
//				)
//				""", bundleId, atpId, networkId);
//
//		log.info("Bundle mapped to ATP. atpId={}, bundleId={}, networkId={}", atpId, bundleId, networkId);
//	}
//
//	private Long getNextServicePackageId() {
//
//		Long maxId = jdbcTemplate.queryForObject("""
//				SELECT NVL(MAX(SERVICE_PACKAGE_ID), 1000)
//				FROM CS_RAT_SERVICE_PACKAGE
//				""", Long.class);
//
//		Long nextSeq = jdbcTemplate.queryForObject("""
//				SELECT seq_service_pack_id.NEXTVAL
//				FROM DUAL
//				""", Long.class);
//
//		if (nextSeq <= maxId) {
//			log.warn("Sequence is behind. seqNext={}, tableMax={}. Using max+1={}", nextSeq, maxId, maxId + 1);
//			return maxId + 1;
//		}
//
//		return nextSeq;
//	}
//
//	private String resolveUniquePublicityId(String name, Long servicePackageId) {
//
//		Optional<Long> existing = findExistingAtpByPublicityId(name);
//		if (existing.isEmpty()) {
//			return name;
//		}
//
//		return name + "_" + servicePackageId;
//	}
//}



//WORKING


//package com.xius.librarybuilder.repository;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.dao.DuplicateKeyException;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Repository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Repository
//@RequiredArgsConstructor
//@Slf4j
//public class ServicePackageRepository {
//
//	private final JdbcTemplate jdbcTemplate;
//
//	public Optional<Long> findExistingAtp(Long networkId, String name) {
//
//		List<Long> ids = jdbcTemplate.query("""
//				SELECT SERVICE_PACKAGE_ID
//				FROM CS_RAT_SERVICE_PACKAGE
//				WHERE NETWORK_ID = ?
//				  AND UPPER(SERVICE_PACKAGE_DESC) = UPPER(?)
//				  AND ADD_PACK_YN = 'Y'
//				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), networkId, name);
//
//		return ids.stream().findFirst();
//	}
//
//	// Recovery-only lookup: the unique index (UK_SVC_PKG_NW_ID) is on
//	// (SERVICE_PACKAGE_DESC, NETWORK_ID) regardless of ADD_PACK_YN. If an
//	// INSERT collides with it, findExistingAtp()'s 'Y' filter alone isn't
//	// enough to recover the row that caused the collision, so this ignores
//	// ADD_PACK_YN specifically to find whatever row is blocking the insert.
//	private Optional<Long> findByDescAndNetworkIgnoringPackFlag(Long networkId, String name) {
//
//		List<Long> ids = jdbcTemplate.query("""
//				SELECT SERVICE_PACKAGE_ID
//				FROM CS_RAT_SERVICE_PACKAGE
//				WHERE NETWORK_ID = ?
//				  AND UPPER(SERVICE_PACKAGE_DESC) = UPPER(?)
//				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), networkId, name);
//
//		return ids.stream().findFirst();
//	}
//
//	public Optional<Long> findExistingAtpByPublicityId(String publicityId) {
//
//		List<Long> ids = jdbcTemplate.query("""
//				SELECT SERVICE_PACKAGE_ID
//				FROM CS_RAT_SERVICE_PACKAGE
//				WHERE UPPER(PUBLICITY_ID) = UPPER(?)
//				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), publicityId);
//
//		return ids.stream().findFirst();
//	}
//
//	public Long createAtp(String atpName, Long networkId, BigDecimal rentalAmount, Integer rentalPeriod,
//			Integer serviceDuration) {
//
//		Optional<Long> existing = findExistingAtp(networkId, atpName);
//		if (existing.isPresent()) {
//			log.info("ATP already exists. Reusing servicePackageId={}", existing.get());
//			return existing.get();
//		}
//
//		Long servicePackageId = getNextServicePackageId();
//		String name = atpName != null ? atpName : "ATP_" + servicePackageId;
//		String publicityId = resolveUniquePublicityId(name, servicePackageId);
//
//		try {
//
//			jdbcTemplate.update("""
//					INSERT INTO CS_RAT_SERVICE_PACKAGE
//					(
//					    SERVICE_PACKAGE_ID,
//					    SERVICE_PACKAGE_DESC,
//					    RENTAL_AMOUNT,
//					    ACTIVATION_CHARGE,
//					    NETWORK_ID,
//					    TAX1, TAX2, TAX3,
//					    ADD_PACK_YN,
//					    RENTAL_TYPE,
//					    RENTAL_PERIOD,
//					    ASP_TYPE,
//					    END_DATE,
//					    SERVICE_DURATION,
//					    ATP_CATEGORY,
//					    PUBLICITY_ID,
//					    CHARGE_ON_FIRST_USAGE_YN
//					)
//					VALUES
//					(
//					    ?, ?, ?, 0, ?,
//					    0, 0, 0,
//					    'Y', 'DAYS',
//					    ?, 'U',
//					    ?,
//					    ?,
//					    'OT',
//					    ?,
//					    'N'
//					)
//					""", servicePackageId, name, rentalAmount != null ? rentalAmount : BigDecimal.ZERO, networkId,
//					rentalPeriod != null ? rentalPeriod : 30, java.sql.Date.valueOf(LocalDate.now().plusYears(10)),
//					serviceDuration != null ? serviceDuration : 30, publicityId);
//
//			log.info("ATP CREATED -> servicePackageId={}, name={}", servicePackageId, name);
//			return servicePackageId;
//
//		} catch (DuplicateKeyException e) {
//
//			Optional<Long> recovered = findByDescAndNetworkIgnoringPackFlag(networkId, name);
//
//			if (recovered.isPresent()) {
//				log.warn(
//						"Insert collided with existing row not flagged ADD_PACK_YN='Y'. "
//								+ "Reusing servicePackageId={} anyway. Consider fixing that row's ADD_PACK_YN.",
//						recovered.get());
//				return recovered.get();
//			}
//
//			throw e;
//		}
//	}
//
//	public void mapServicePlanToAtp(Long servicePackageId, Long servicePlanId, Long networkId) {
//
//		Integer count = jdbcTemplate.queryForObject("""
//				SELECT COUNT(1)
//				FROM CS_RAT_SERVICE_PLAN_PACKAGE
//				WHERE SERVICE_PACKAGE_ID = ?
//				  AND SERVICE_PLAN_ID = ?
//				  AND NETWORK_ID = ?
//				""", Integer.class, servicePackageId, servicePlanId, networkId);
//
//		if (count != null && count > 0) {
//			log.info("Service plan mapping already exists. servicePackageId={}, servicePlanId={}", servicePackageId,
//					servicePlanId);
//			return;
//		}
//
//		jdbcTemplate.update("""
//				INSERT INTO CS_RAT_SERVICE_PLAN_PACKAGE
//				(SERVICE_PACKAGE_ID, SERVICE_PLAN_ID, NETWORK_ID)
//				VALUES (?, ?, ?)
//				""", servicePackageId, servicePlanId, networkId);
//
//		log.info("Service plan mapped to ATP. servicePackageId={}, servicePlanId={}", servicePackageId, servicePlanId);
//	}
//
//	public void mapBundleToAtp(Long atpId, Long bundleId, Long networkId) {
//
//		Integer count = jdbcTemplate.queryForObject("""
//				SELECT COUNT(1)
//				FROM CS_ATP_ACCUMU_BON_DISC_MAP
//				WHERE ATP_ID = ?
//				  AND BUNDLE_OR_DISCOUNT_ID = ?
//				  AND PLAN_TYPE = 'B'
//				  AND NETWORK_ID = ?
//				""", Integer.class, atpId, bundleId, networkId);
//
//		if (count != null && count > 0) {
//			log.info("Bundle already mapped to ATP. atpId={}, bundleId={}", atpId, bundleId);
//			return;
//		}
//
//		jdbcTemplate.update("""
//				INSERT INTO CS_ATP_ACCUMU_BON_DISC_MAP
//				(
//				    ACCUMULATOR_ID,
//				    BUNDLE_OR_DISCOUNT_ID,
//				    ATP_ID,
//				    PLAN_TYPE,
//				    NETWORK_ID
//				)
//				VALUES
//				(
//				    NULL,
//				    ?,
//				    ?,
//				    'B',
//				    ?
//				)
//				""", bundleId, atpId, networkId);
//
//		log.info("Bundle mapped to ATP. atpId={}, bundleId={}, networkId={}", atpId, bundleId, networkId);
//	}
//
//	private Long getNextServicePackageId() {
//
//		Long maxId = jdbcTemplate.queryForObject("""
//				SELECT NVL(MAX(SERVICE_PACKAGE_ID), 1000)
//				FROM CS_RAT_SERVICE_PACKAGE
//				""", Long.class);
//
//		Long nextSeq = jdbcTemplate.queryForObject("""
//				SELECT seq_service_pack_id.NEXTVAL
//				FROM DUAL
//				""", Long.class);
//
//		if (nextSeq <= maxId) {
//			log.warn("Sequence is behind. seqNext={}, tableMax={}. Using max+1={}", nextSeq, maxId, maxId + 1);
//			return maxId + 1;
//		}
//
//		return nextSeq;
//	}
//
//	private String resolveUniquePublicityId(String name, Long servicePackageId) {
//
//		Optional<Long> existing = findExistingAtpByPublicityId(name);
//		if (existing.isEmpty()) {
//			return name;
//		}
//
//		return name + "_" + servicePackageId;
//	}
//}
































package com.xius.librarybuilder.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class ServicePackageRepository {

	private final JdbcTemplate jdbcTemplate;

	public Optional<Long> findExistingAtp(Long networkId, String name) {

		List<Long> ids = jdbcTemplate.query("""
				SELECT SERVICE_PACKAGE_ID
				FROM CS_RAT_SERVICE_PACKAGE
				WHERE NETWORK_ID = ?
				  AND UPPER(SERVICE_PACKAGE_DESC) = UPPER(?)
				  AND ADD_PACK_YN = 'Y'
				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), networkId, name);

		return ids.stream().findFirst();
	}

	public Optional<Long> findExistingAtpByPublicityId(String publicityId) {

		List<Long> ids = jdbcTemplate.query("""
				SELECT SERVICE_PACKAGE_ID
				FROM CS_RAT_SERVICE_PACKAGE
				WHERE UPPER(PUBLICITY_ID) = UPPER(?)
				""", (rs, n) -> rs.getLong("SERVICE_PACKAGE_ID"), publicityId);

		return ids.stream().findFirst();
	}

	public Long createAtp(String atpName, Long networkId, String chargeId, BigDecimal rentalAmount,
			Integer rentalPeriod, Integer serviceDuration) {

		Long servicePackageId = getNextServicePackageId();
		String name = atpName != null ? atpName : "ATP_" + servicePackageId;
		String publicityId = resolveUniquePublicityId(name, servicePackageId);

		try {
			jdbcTemplate.update("""
					INSERT INTO CS_RAT_SERVICE_PACKAGE
					(
					    SERVICE_PACKAGE_ID,
					    SERVICE_PACKAGE_DESC,
					    RENTAL_AMOUNT,
					    ACTIVATION_CHARGE,
					    NETWORK_ID,
					    TAX1, TAX2, TAX3,
					    CHARGE_ID,
					    ADD_PACK_YN,
					    RENTAL_TYPE,
					    RENTAL_PERIOD,
					    ASP_TYPE,
					    END_DATE,
					    SERVICE_DURATION,
					    ATP_CATEGORY,
					    PUBLICITY_ID,
					    CHARGE_ON_FIRST_USAGE_YN
					)
					VALUES
					(
					    ?, ?, ?, 0, ?,
					    0, 0, 0,
					    ?, 'Y',
					    'DAYS', ?,
					    'U',
					    ?,
					    ?,
					    'OT',
					    ?,
					    'N'
					)
					""", servicePackageId, name, rentalAmount != null ? rentalAmount : BigDecimal.ZERO, networkId,
					chargeId != null ? chargeId : "", rentalPeriod != null ? rentalPeriod : 30,
					java.sql.Date.valueOf(LocalDate.now().plusYears(10)),
					serviceDuration != null ? serviceDuration : 30, publicityId);

			log.info("ATP CREATED -> servicePackageId={}, name={}", servicePackageId, name);
			return servicePackageId;

		} catch (DuplicateKeyException e) {
			Optional<Long> existing = findExistingAtp(networkId, name);
			if (existing.isPresent()) {
				log.info("ATP already exists. Reusing servicePackageId={}", existing.get());
				return existing.get();
			}
			throw e;
		}
	}

	public void mapServicePlanToAtp(Long servicePackageId, Long servicePlanId, Long networkId) {

		Integer count = jdbcTemplate.queryForObject("""
				SELECT COUNT(1)
				FROM CS_RAT_SERVICE_PLAN_PACKAGE
				WHERE SERVICE_PACKAGE_ID = ?
				  AND SERVICE_PLAN_ID = ?
				  AND NETWORK_ID = ?
				""", Integer.class, servicePackageId, servicePlanId, networkId);

		if (count != null && count > 0) {
			log.info("Service plan mapping already exists. servicePackageId={}, servicePlanId={}", servicePackageId,
					servicePlanId);
			return;
		}

		jdbcTemplate.update("""
				INSERT INTO CS_RAT_SERVICE_PLAN_PACKAGE
				(SERVICE_PACKAGE_ID, SERVICE_PLAN_ID, NETWORK_ID)
				VALUES (?, ?, ?)
				""", servicePackageId, servicePlanId, networkId);

		log.info("Service plan mapped to ATP. servicePackageId={}, servicePlanId={}", servicePackageId, servicePlanId);
	}

	public void mapBundleToAtp(Long atpId, Long bundleId, Long networkId) {

		Integer count = jdbcTemplate.queryForObject("""
				SELECT COUNT(1)
				FROM CS_ATP_ACCUMU_BON_DISC_MAP
				WHERE ATP_ID = ?
				  AND BUNDLE_OR_DISCOUNT_ID = ?
				  AND PLAN_TYPE = 'B'
				  AND NETWORK_ID = ?
				""", Integer.class, atpId, bundleId, networkId);

		if (count != null && count > 0) {
			log.info("Bundle already mapped to ATP. atpId={}, bundleId={}", atpId, bundleId);
			return;
		}

		jdbcTemplate.update("""
				INSERT INTO CS_ATP_ACCUMU_BON_DISC_MAP
				(
				    ACCUMULATOR_ID,
				    BUNDLE_OR_DISCOUNT_ID,
				    ATP_ID,
				    PLAN_TYPE,
				    NETWORK_ID
				)
				VALUES
				(
				    NULL,
				    ?,
				    ?,
				    'B',
				    ?
				)
				""", bundleId, atpId, networkId);

		log.info("Bundle mapped to ATP. atpId={}, bundleId={}, networkId={}", atpId, bundleId, networkId);
	}

	private Long getNextServicePackageId() {

		Long maxId = jdbcTemplate.queryForObject("""
				SELECT NVL(MAX(SERVICE_PACKAGE_ID), 1000)
				FROM CS_RAT_SERVICE_PACKAGE
				""", Long.class);

		Long nextSeq = jdbcTemplate.queryForObject("""
				SELECT seq_service_pack_id.NEXTVAL
				FROM DUAL
				""", Long.class);

		if (nextSeq <= maxId) {
			log.warn("Sequence is behind. seqNext={}, tableMax={}. Using max+1={}", nextSeq, maxId, maxId + 1);
			return maxId + 1;
		}

		return nextSeq;
	}

	private String resolveUniquePublicityId(String name, Long servicePackageId) {

		Optional<Long> existing = findExistingAtpByPublicityId(name);
		if (existing.isEmpty()) {
			return name;
		}

		return name + "_" + servicePackageId;
	}
}