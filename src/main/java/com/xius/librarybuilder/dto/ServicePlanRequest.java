package com.xius.librarybuilder.dto;

import lombok.Data;

@Data
public class ServicePlanRequest {

	private String servicePlanDesc;
	private Long networkId;
	private Integer priority;
	private String status;
	private String createdBy;

	// NOTE: CS_RAT_SERVICE_PLANS.BUNDLE_ID is VARCHAR2(10) while
	// BNDL_MT_BUNDLE.BUNDLE_ID is NUMBER — confirm this is intentional.
	// Stored here as String to match the column as given.
	private String bundleId;

	private Integer servicePlanFreqFromHrs;
	private Integer servicePlanFreqToHrs;
	private String limitedHoursYn;
	private String limitedNetworksYn;
	private String bndlWithSpYn;
	private String groupsAllowed;
	private String zoneBasedVipPlanFlagYn;

	// "R" (rating) or "B" (billing) — stored in SERVICE_PLAN_TYPE
	private String servicePlanType;

	// e.g. VOICE -> 1, DATA -> 3, CALL_ALERT -> 101
	private Integer typeOfService;

	// Rating-only fields (null/unused for billing entries)
	private String allowMtc;
	private String allowMoc;
	private String allowNldMo;
	private String allowIldMo;
	private String ratingType;
	private String allowData;
	private String allowNtnlRmData;
	private String allowIntRmData;
}