package com.xius.librarybuilder.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.xius.librarybuilder.dto.TariffPlanRequest;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TariffPlanRepository {

	private final JdbcTemplate jdbcTemplate;

	public Long getNextServicePackageId() {

		Long maxId = jdbcTemplate.queryForObject("""
				SELECT NVL(MAX(SERVICE_PACKAGE_ID),0)
				FROM CS_RAT_SERVICE_PACKAGE
				""", Long.class);

		return maxId + 1;
	}

	public void createTariffPlan(Long servicePackageId, TariffPlanRequest request) {

		jdbcTemplate.update("""
				INSERT INTO CS_RAT_SERVICE_PACKAGE
				(
				    SERVICE_PACKAGE_ID,
				    SERVICE_PACKAGE_DESC,
				    NETWORK_ID,
				    ADD_PACK_YN,
				    ASP_TYPE,
				    END_DATE,
				    ATP_CATEGORY
				)
				VALUES
				(
				    ?, ?, ?, ?, ?,
				    TO_DATE(?, 'MM/DD/YYYY'),
				    ?
				)
				""", servicePackageId, request.getTariffPlanName(), request.getNetworkId(), "N", request.getAspType(),
				request.getEndDate(), "OT");
	}
}
