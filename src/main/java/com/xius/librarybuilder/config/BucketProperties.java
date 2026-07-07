package com.xius.librarybuilder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "telecom.bucket")
public class BucketProperties {

    private Integer validity;
    private String status;
    private String unitType;

    private String bucketType;
    private Long networkId;
    private String createdBy;

    private String iterativeBucketYn;
    private Integer iterativeCounts;

    private String rollOverYn;
    private String extendValidityYn;
    private String unlimitedUsageYn;

    private Integer dayType;

	public Integer getValidity() {
		return validity;
	}

	public void setValidity(Integer validity) {
		this.validity = validity;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getUnitType() {
		return unitType;
	}

	public void setUnitType(String unitType) {
		this.unitType = unitType;
	}

	public String getBucketType() {
		return bucketType;
	}

	public void setBucketType(String bucketType) {
		this.bucketType = bucketType;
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

	public String getIterativeBucketYn() {
		return iterativeBucketYn;
	}

	public void setIterativeBucketYn(String iterativeBucketYn) {
		this.iterativeBucketYn = iterativeBucketYn;
	}

	public Integer getIterativeCounts() {
		return iterativeCounts;
	}

	public void setIterativeCounts(Integer iterativeCounts) {
		this.iterativeCounts = iterativeCounts;
	}

	public String getRollOverYn() {
		return rollOverYn;
	}

	public void setRollOverYn(String rollOverYn) {
		this.rollOverYn = rollOverYn;
	}

	public String getExtendValidityYn() {
		return extendValidityYn;
	}

	public void setExtendValidityYn(String extendValidityYn) {
		this.extendValidityYn = extendValidityYn;
	}

	public String getUnlimitedUsageYn() {
		return unlimitedUsageYn;
	}

	public void setUnlimitedUsageYn(String unlimitedUsageYn) {
		this.unlimitedUsageYn = unlimitedUsageYn;
	}

	public Integer getDayType() {
		return dayType;
	}

	public void setDayType(Integer dayType) {
		this.dayType = dayType;
	}

    // getters/setters
}