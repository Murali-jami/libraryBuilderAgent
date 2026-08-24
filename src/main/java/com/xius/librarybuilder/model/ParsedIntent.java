package com.xius.librarybuilder.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.xius.librarybuilder.dto.SimRange;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParsedIntent {

    private String action;

    @JsonAlias({"object", "object_type", "objectType"})
    private String objectType;

    private Long networkId;

    private String bucketName;
    private String bundleName;
    private String atpName;
    private String servicePlanName;
    private String tariffPackageName;
    private String tariffPlanType; 

    private Double charge;
    private Integer validity;
    private Boolean renewal;

    private List<Benefit> benefits;

    // private String simImsiFlag;
    // private List<SimRange> simRanges;

    // private String activationNotificationType;
    // private String expiryNotificationType;
    // private Integer expiryNotificationThreshold;
    // private Integer planExpNotifThresholdHrs;
    // private String zoneBasedVipPlanFlagYn;

   // private List<String> workflowReasoning;

    // Service Plan fields
    // private String servicePlanType;      
    // private String servicePlanTypeName;  
    // private String serviceType;          
    // private Integer typeOfService;

    // private String createdBy;
    // private Integer priority;
    // private String status;

    // private Integer planHoursFrom;
    // private Integer planHoursTo;

    // private String limitedHoursYn;
    // private String limitedNetworksYn;
    // private String bndlWithSpYn;
    // private String groupsAllowed;

    // private String allowMtc;
    // private String allowMoc;
    // private String allowNldMo;
    // private String allowIldMo;
    // private String allowData;
    // private String allowNtnlRmData;
    // private String allowIntRmData;

    // private String ratingType;
     private List<String> serviceTypes;

      private String tariffPlanName;
    public String getTariffPlanName() {
        return tariffPlanName;
    }

    public void setTariffPlanName(String tariffPlanName) {
        this.tariffPlanName = tariffPlanName;
    }

    public List<String> getServiceTypes() {
        return serviceTypes;
    }

    public void setServiceTypes(List<String> serviceTypes) {
        this.serviceTypes = serviceTypes;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public Long getNetworkId() {
        return networkId;
    }

    public void setNetworkId(Long networkId) {
        this.networkId = networkId;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getBundleName() {
        return bundleName;
    }

    public void setBundleName(String bundleName) {
        this.bundleName = bundleName;
    }

    public String getAtpName() {
        return atpName;
    }

    public void setAtpName(String atpName) {
        this.atpName = atpName;
    }

    public String getServicePlanName() {
        return servicePlanName;
    }

    public void setServicePlanName(String servicePlanName) {
        this.servicePlanName = servicePlanName;
    }

    public String getTariffPackageName() {
        return tariffPackageName;
    }

    public void setTariffPackageName(String tariffPackageName) {
        this.tariffPackageName = tariffPackageName;
    }

    public String getTariffPlanType() {
        return tariffPlanType;
    }

    public void setTariffPlanType(String tariffPlanType) {
        this.tariffPlanType = tariffPlanType;
    }

    public Double getCharge() {
        return charge;
    }

    public void setCharge(Double charge) {
        this.charge = charge;
    }

    public Integer getValidity() {
        return validity;
    }

    public void setValidity(Integer validity) {
        this.validity = validity;
    }

    public Boolean getRenewal() {
        return renewal;
    }

    public void setRenewal(Boolean renewal) {
        this.renewal = renewal;
    }

    public List<Benefit> getBenefits() {
        return benefits;
    }

    public void setBenefits(List<Benefit> benefits) {
        this.benefits = benefits;
    }

    // public String getSimImsiFlag() {
    //     return simImsiFlag;
    // }

    // public void setSimImsiFlag(String simImsiFlag) {
    //     this.simImsiFlag = simImsiFlag;
    // }

    // public List<SimRange> getSimRanges() {
    //     return simRanges;
    // }

    // public void setSimRanges(List<SimRange> simRanges) {
    //     this.simRanges = simRanges;
    // }

    // public String getActivationNotificationType() {
    //     return activationNotificationType;
    // }

    // public void setActivationNotificationType(String activationNotificationType) {
    //     this.activationNotificationType = activationNotificationType;
    // }

    // public String getExpiryNotificationType() {
    //     return expiryNotificationType;
    // }

    // public void setExpiryNotificationType(String expiryNotificationType) {
    //     this.expiryNotificationType = expiryNotificationType;
    // }

    // public Integer getExpiryNotificationThreshold() {
    //     return expiryNotificationThreshold;
    // }

    // public void setExpiryNotificationThreshold(Integer expiryNotificationThreshold) {
    //     this.expiryNotificationThreshold = expiryNotificationThreshold;
    // }

    // public Integer getPlanExpNotifThresholdHrs() {
    //     return planExpNotifThresholdHrs;
    // }

    // public void setPlanExpNotifThresholdHrs(Integer planExpNotifThresholdHrs) {
    //     this.planExpNotifThresholdHrs = planExpNotifThresholdHrs;
    // }

    // public String getZoneBasedVipPlanFlagYn() {
    //     return zoneBasedVipPlanFlagYn;
    // }

    // public void setZoneBasedVipPlanFlagYn(String zoneBasedVipPlanFlagYn) {
    //     this.zoneBasedVipPlanFlagYn = zoneBasedVipPlanFlagYn;
    // }

//    public List<String> getWorkflowReasoning() {
//        return workflowReasoning;
//    }
//
//    public void setWorkflowReasoning(List<String> workflowReasoning) {
//        this.workflowReasoning = workflowReasoning;
//    }

    // public String getServicePlanType() {
    //     return servicePlanType;
    // }

    // public void setServicePlanType(String servicePlanType) {
    //     this.servicePlanType = servicePlanType;
    // }

    // public String getServicePlanTypeName() {
    //     return servicePlanTypeName;
    // }

    // public void setServicePlanTypeName(String servicePlanTypeName) {
    //     this.servicePlanTypeName = servicePlanTypeName;
    // }

    // public String getServiceType() {
    //     return serviceType;
    // }

    // public void setServiceType(String serviceType) {
    //     this.serviceType = serviceType;
    // }

    // public Integer getTypeOfService() {
    //     return typeOfService;
    // }

    // public void setTypeOfService(Integer typeOfService) {
    //     this.typeOfService = typeOfService;
    // }

    // public String getCreatedBy() {
    //     return createdBy;
    // }

    // public void setCreatedBy(String createdBy) {
    //     this.createdBy = createdBy;
    // }

    // public Integer getPriority() {
    //     return priority;
    // }

    // public void setPriority(Integer priority) {
    //     this.priority = priority;
    // }

    // public String getStatus() {
    //     return status;
    // }

    // public void setStatus(String status) {
    //     this.status = status;
    // }

    // public Integer getPlanHoursFrom() {
    //     return planHoursFrom;
    // }

    // public void setPlanHoursFrom(Integer planHoursFrom) {
    //     this.planHoursFrom = planHoursFrom;
    // }

    // public Integer getPlanHoursTo() {
    //     return planHoursTo;
    // }

    // public void setPlanHoursTo(Integer planHoursTo) {
    //     this.planHoursTo = planHoursTo;
    // }

    // public String getLimitedHoursYn() {
    //     return limitedHoursYn;
    // }

    // public void setLimitedHoursYn(String limitedHoursYn) {
    //     this.limitedHoursYn = limitedHoursYn;
    // }

    // public String getLimitedNetworksYn() {
    //     return limitedNetworksYn;
    // }

    // public void setLimitedNetworksYn(String limitedNetworksYn) {
    //     this.limitedNetworksYn = limitedNetworksYn;
    // }

    // public String getBndlWithSpYn() {
    //     return bndlWithSpYn;
    // }

    // public void setBndlWithSpYn(String bndlWithSpYn) {
    //     this.bndlWithSpYn = bndlWithSpYn;
    // }

    // public String getGroupsAllowed() {
    //     return groupsAllowed;
    // }

    // public void setGroupsAllowed(String groupsAllowed) {
    //     this.groupsAllowed = groupsAllowed;
    // }

    // public String getAllowMtc() {
    //     return allowMtc;
    // }

    // public void setAllowMtc(String allowMtc) {
    //     this.allowMtc = allowMtc;
    // }

    // public String getAllowMoc() {
    //     return allowMoc;
    // }

    // public void setAllowMoc(String allowMoc) {
    //     this.allowMoc = allowMoc;
    // }

    // public String getAllowNldMo() {
    //     return allowNldMo;
    // }

    // public void setAllowNldMo(String allowNldMo) {
    //     this.allowNldMo = allowNldMo;
    // }

    // public String getAllowIldMo() {
    //     return allowIldMo;
    // }

    // public void setAllowIldMo(String allowIldMo) {
    //     this.allowIldMo = allowIldMo;
    // }

    // public String getAllowData() {
    //     return allowData;
    // }

    // public void setAllowData(String allowData) {
    //     this.allowData = allowData;
    // }

    // public String getAllowNtnlRmData() {
    //     return allowNtnlRmData;
    // }

    // public void setAllowNtnlRmData(String allowNtnlRmData) {
    //     this.allowNtnlRmData = allowNtnlRmData;
    // }

    // public String getAllowIntRmData() {
    //     return allowIntRmData;
    // }

    // public void setAllowIntRmData(String allowIntRmData) {
    //     this.allowIntRmData = allowIntRmData;
    // }

    // public String getRatingType() {
    //     return ratingType;
    // }

    // public void setRatingType(String ratingType) {
    //     this.ratingType = ratingType;
    // }
}