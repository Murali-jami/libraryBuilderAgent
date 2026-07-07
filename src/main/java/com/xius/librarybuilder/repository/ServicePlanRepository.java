package com.xius.librarybuilder.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.xius.librarybuilder.dto.ServicePlanRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@RequiredArgsConstructor
@Slf4j
public class ServicePlanRepository {

    private final JdbcTemplate jdbcTemplate;

    public Optional<Long> findExistingServicePlan(ServicePlanRequest request) {

        log.debug("Checking existing service plan by desc. servicePlanDesc={}, networkId={}",
                request.getServicePlanDesc(),
                request.getNetworkId());

        List<Long> byDesc = jdbcTemplate.query(
                """
                SELECT SERVICE_PLAN_ID
                FROM CS_RAT_SERVICE_PLANS
                WHERE NETWORK_ID = ?
                  AND UPPER(SERVICE_PLAN_DESC) = UPPER(?)
                """,
                (rs, rowNum) -> rs.getLong("SERVICE_PLAN_ID"),
                request.getNetworkId(),
                request.getServicePlanDesc());

        if (!byDesc.isEmpty()) {
            log.info("Service plan REUSED by description. servicePlanId={}, desc={}",
                    byDesc.get(0), request.getServicePlanDesc());
            return Optional.of(byDesc.get(0));
        }

        log.debug("Checking existing service plan by config. networkId={}, servicePlanType={}, typeOfService={}, bundleId={}",
                request.getNetworkId(),
                request.getServicePlanType(),
                request.getTypeOfService(),
                request.getBundleId());

        List<Long> byConfig = jdbcTemplate.query(
                """
                SELECT SERVICE_PLAN_ID
                FROM CS_RAT_SERVICE_PLANS
                WHERE NETWORK_ID = ?
                  AND SERVICE_PLAN_TYPE = ?
                  AND TYPE_OF_SERVICE = ?
                  AND BUNDLE_ID = ?
                """,
                (rs, rowNum) -> rs.getLong("SERVICE_PLAN_ID"),
                request.getNetworkId(),
                request.getServicePlanType(),
                request.getTypeOfService(),
                request.getBundleId());

        if (!byConfig.isEmpty()) {
            log.info("Service plan REUSED by config. servicePlanId={}, type={}, typeOfService={}, bundleId={}",
                    byConfig.get(0),
                    request.getServicePlanType(),
                    request.getTypeOfService(),
                    request.getBundleId());
            return Optional.of(byConfig.get(0));
        }

        log.debug("No existing service plan found. New service plan will be created.");
        return Optional.empty();
    }

//    public Long getNextServicePlanSequence() {
//
//        Long seq = jdbcTemplate.queryForObject(
//                "SELECT SEQ_SERVICE_PLAN_ID.NEXTVAL FROM DUAL",
//                Long.class);
//
//        log.debug("Generated service plan sequence={}", seq);
//
//        return seq;
//    }
//    
    
    
    
    public Long getNextServicePlanSequence() {

        Long maxId = jdbcTemplate.queryForObject("""
                SELECT NVL(MAX(SERVICE_PLAN_ID), 0)
                FROM CS_RAT_SERVICE_PLANS
                """, Long.class);

        Long nextId = maxId + 1;

        log.info("Generated servicePlanId from table max. maxId={}, servicePlanId={}",
                maxId, nextId);

        return nextId;
    }
    
    
    

    public void createServicePlan(Long servicePlanId, ServicePlanRequest request) {

        log.info("Creating service plan. servicePlanId={}, desc={}, type={}, typeOfService={}, networkId={}, bundleId={}",
                servicePlanId,
                request.getServicePlanDesc(),
                request.getServicePlanType(),
                request.getTypeOfService(),
                request.getNetworkId(),
                request.getBundleId());

        jdbcTemplate.update(
                """
                INSERT INTO CS_RAT_SERVICE_PLANS
                (
                    NETWORK_ID,
                    SERVICE_PLAN_ID,
                    SERVICE_PLAN_DESC,
                    SERVICE_PLAN_TYPE,
                    TYPE_OF_SERVICE,
                    PRIORITY,
                    LIMITED_HOURS_YN,
                    SERVICE_PLAN_FREQ_FROM_HRS,
                    SERVICE_PLAN_FREQ_TO_HRS,
                    ALLOW_MTC,
                    ALLOW_MOC,
                    ALLOW_NLD_MO,
                    ALLOW_ILD_MO,
                    ALLOW_DATA,
                    RATING_TYPE,
                    LIMITED_NETWORKS_YN,
                    BNDL_WITH_SP_YN,
                    BUNDLE_ID,
                    CREATED_DATE,
                    CREATED_BY,
                    STATUS,
                    GROUPS_ALLOWED,
                    ALLOW_NTNL_RM_DATA,
                    ALLOW_INT_RM_DATA,
                    ZONE_BASED_VIP_PLAN_FLAG_YN
                )
                VALUES
                (
                    ?, ?, UPPER(?),
                    ?, ?, ?,
                    ?, ?, ?,
                    ?, ?, ?,
                    ?, ?, ?,
                    ?, ?, ?,
                    SYSDATE, ?, ?,
                    ?, ?, ?,
                    ?
                )
                """,
                request.getNetworkId(),
                servicePlanId,
                request.getServicePlanDesc(),
                request.getServicePlanType(),
                request.getTypeOfService(),
                request.getPriority(),
                request.getLimitedHoursYn(),
                request.getServicePlanFreqFromHrs(),
                request.getServicePlanFreqToHrs(),
                request.getAllowMtc(),
                request.getAllowMoc(),
                request.getAllowNldMo(),
                request.getAllowIldMo(),
                request.getAllowData(),
                request.getRatingType(),
                request.getLimitedNetworksYn(),
                request.getBndlWithSpYn(),
                request.getBundleId(),
                request.getCreatedBy(),
                request.getStatus(),
                request.getGroupsAllowed(),
                request.getAllowNtnlRmData(),
                request.getAllowIntRmData(),
                request.getZoneBasedVipPlanFlagYn());

        log.info("Service plan CREATED in DB. servicePlanId={}, desc={}",
                servicePlanId,
                request.getServicePlanDesc());
    }
}