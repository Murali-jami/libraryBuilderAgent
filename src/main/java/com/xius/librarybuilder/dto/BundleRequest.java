package com.xius.librarybuilder.dto;

import java.util.List;


public class BundleRequest {

    private String bundleName;

    private Long networkId;

    public String getBundleName() {
		return bundleName;
	}

	public void setBundleName(String bundleName) {
		this.bundleName = bundleName;
	}

	public Long getNetworkId() {
		return networkId;
	}

	public void setNetworkId(Long networkId) {
		this.networkId = networkId;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(String validFrom) {
		this.validFrom = validFrom;
	}

	public String getValidTo() {
		return validTo;
	}

	public void setValidTo(String validTo) {
		this.validTo = validTo;
	}

	public String getSimImsiFlag() {
		return simImsiFlag;
	}

	public void setSimImsiFlag(String simImsiFlag) {
		this.simImsiFlag = simImsiFlag;
	}

	public String getImmediateFlag() {
		return immediateFlag;
	}

	public void setImmediateFlag(String immediateFlag) {
		this.immediateFlag = immediateFlag;
	}

	public List<SimRange> getSimRanges() {
		return simRanges;
	}

	public void setSimRanges(List<SimRange> simRanges) {
		this.simRanges = simRanges;
	}

	public String getActivationNotificationType() {
		return activationNotificationType;
	}

	public void setActivationNotificationType(String activationNotificationType) {
		this.activationNotificationType = activationNotificationType;
	}

	public String getExpiryNotificationType() {
		return expiryNotificationType;
	}

	public void setExpiryNotificationType(String expiryNotificationType) {
		this.expiryNotificationType = expiryNotificationType;
	}

	public Integer getExpiryNotificationThreshold() {
		return expiryNotificationThreshold;
	}

	public void setExpiryNotificationThreshold(Integer expiryNotificationThreshold) {
		this.expiryNotificationThreshold = expiryNotificationThreshold;
	}

	public Integer getPlanExpNotifThresholdHrs() {
		return planExpNotifThresholdHrs;
	}

	public void setPlanExpNotifThresholdHrs(Integer planExpNotifThresholdHrs) {
		this.planExpNotifThresholdHrs = planExpNotifThresholdHrs;
	}

	public String getZoneBasedVipPlanFlagYn() {
		return zoneBasedVipPlanFlagYn;
	}

	public void setZoneBasedVipPlanFlagYn(String zoneBasedVipPlanFlagYn) {
		this.zoneBasedVipPlanFlagYn = zoneBasedVipPlanFlagYn;
	}

	private String createdBy;

    private String validFrom;

    private String validTo;

    private String simImsiFlag;

    private String immediateFlag;

    private List<SimRange> simRanges;

    private String activationNotificationType;

    private String expiryNotificationType;

    private Integer expiryNotificationThreshold;

    private Integer planExpNotifThresholdHrs;

    private String zoneBasedVipPlanFlagYn;

}