package com.xius.librarybuilder.dto;


import java.math.BigDecimal;

public class BucketRequest {

    private String bucketName;
    private String bucketType;

    private String balanceCategory;
    private Long usageType;

    private BigDecimal bucketUnitValue;
    private String bucketUnitType;

    private Integer validityPeriodDays;

    private String iterativeBucketYn;
    private Integer iterativeCounts;

    private String rollOverYn;
    private String extendValidityYn;

    private String createdBy;
    private Long networkId;

    private Integer priority;

    private String unlimitedUsageYn;
    private Integer dayType;
	public String getBucketName() {
		return bucketName;
	}
	public void setBucketName(String bucketName) {
		this.bucketName = bucketName;
	}
	public String getBucketType() {
		return bucketType;
	}
	public void setBucketType(String bucketType) {
		this.bucketType = bucketType;
	}
	public String getBalanceCategory() {
		return balanceCategory;
	}
	public void setBalanceCategory(String balanceCategory) {
		this.balanceCategory = balanceCategory;
	}
	public Long getUsageType() {
		return usageType;
	}
	public void setUsageType(Long usageType) {
		this.usageType = usageType;
	}
	public BigDecimal getBucketUnitValue() {
		return bucketUnitValue;
	}
	public void setBucketUnitValue(BigDecimal bucketUnitValue) {
		this.bucketUnitValue = bucketUnitValue;
	}
	public String getBucketUnitType() {
		return bucketUnitType;
	}
	public void setBucketUnitType(String bucketUnitType) {
		this.bucketUnitType = bucketUnitType;
	}
	public Integer getValidityPeriodDays() {
		return validityPeriodDays;
	}
	public void setValidityPeriodDays(Integer validityPeriodDays) {
		this.validityPeriodDays = validityPeriodDays;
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
	public String getCreatedBy() {
		return createdBy;
	}
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}
	public Long getNetworkId() {
		return networkId;
	}
	public void setNetworkId(Long networkId) {
		this.networkId = networkId;
	}
	public Integer getPriority() {
		return priority;
	}
	public void setPriority(Integer priority) {
		this.priority = priority;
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
}
