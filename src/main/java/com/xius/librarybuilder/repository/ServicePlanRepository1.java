package com.xius.librarybuilder.repository;

import java.util.Collections;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ServicePlanRepository1 {

    private final JdbcTemplate jdbcTemplate;

    public Long getNextServicePlanId() {

        Long maxId =
                jdbcTemplate.queryForObject(
                        """
                        SELECT NVL(MAX(SERVICE_PLAN_ID),0)
                        FROM CS_RAT_SERVICE_PLANS
                        """,
                        Long.class);

        return maxId + 1;
    }

    public void cloneServicePlan(
            Long sourcePlanId,
            Long targetPlanId,
            String targetName,
            Long networkId) {

        jdbcTemplate.update(
                """
                INSERT INTO CS_RAT_SERVICE_PLANS
                (
                    NETWORK_ID,
                    SERVICE_PLAN_ID,
                    SERVICE_PLAN_DESC,
                    SERVICE_PLAN_TYPE,
                    TYPE_OF_SERVICE,
                    STATUS
                )
                SELECT
                    ?,
                    ?,
                    ?,
                    SERVICE_PLAN_TYPE,
                    TYPE_OF_SERVICE,
                    'CR'
                FROM CS_RAT_SERVICE_PLANS
                WHERE SERVICE_PLAN_ID = ?
                """,
                networkId,
                targetPlanId,
                targetName,
                sourcePlanId);
    }

    public void mapServicePlan(
            Long servicePackageId,
            Long servicePlanId,
            Long networkId) {

        jdbcTemplate.update(
                """
                INSERT INTO CS_RAT_SERVICE_PLAN_PACKAGE
                (
                    SERVICE_PACKAGE_ID,
                    SERVICE_PLAN_ID,
                    NETWORK_ID
                )
                VALUES
                (
                    ?, ?, ?
                )
                """,
                servicePackageId,
                servicePlanId,
                networkId);
    }

    public void createAtpMappings(
            Long servicePackageId,
            Long networkId,
            List<Integer> basicServiceIds) {

        String placeholders =
                String.join(",",
                        Collections.nCopies(
                                basicServiceIds.size(),
                                "?"));

        String sql =
                """
                SELECT
                    BASIC_SERVICE_ID,
                    DERIVED_SERVICE_ID
                FROM CS_RAT_SVCPLAN_SERVICES_MAP
                WHERE BASIC_SERVICE_ID IN (%s)
                """
                .formatted(placeholders);

        jdbcTemplate.query(
                sql,
                rs -> {

                    jdbcTemplate.update(
                            """
                            INSERT INTO CS_RAT_SERVICE_ATP_MAP
                            (
                                NETWORK_ID,
                                SERVICE_PACKAGE_ID,
                                BASIC_SERVICE_ID,
                                DERIVED_SERVICE_ID
                            )
                            VALUES
                            (
                                ?, ?, ?, ?
                            )
                            """,
                            networkId,
                            servicePackageId,
                            rs.getInt("BASIC_SERVICE_ID"),
                            rs.getInt("DERIVED_SERVICE_ID"));

                },
                basicServiceIds.toArray());
    }
}