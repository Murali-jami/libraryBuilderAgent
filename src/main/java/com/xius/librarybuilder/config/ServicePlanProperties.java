package com.xius.librarybuilder.config;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "telecom.serviceplan")
public class ServicePlanProperties {

	private Common common = new Common();
	private PlanGroup rating = new PlanGroup();
	private PlanGroup billing = new PlanGroup();

	public Common getCommon() {
		return common;
	}

	public void setCommon(Common common) {
		this.common = common;
	}

	public PlanGroup getRating() {
		return rating;
	}

	public void setRating(PlanGroup rating) {
		this.rating = rating;
	}

	public PlanGroup getBilling() {
		return billing;
	}

	public void setBilling(PlanGroup billing) {
		this.billing = billing;
	}

	public static class Common {
		private Long networkId;
		private Integer priority;
		private String status;
		private String createdBy;
		private Integer planHoursFrom;
		private Integer planHoursTo;
		private String limitedHoursYn;
		private String limitedNetworksYn;
		private String bndlWithSpYn;
		private String groupsAllowed;
		private String zoneBasedVipPlanFlagYn;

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

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public String getCreatedBy() {
			return createdBy;
		}

		public void setCreatedBy(String createdBy) {
			this.createdBy = createdBy;
		}

		public Integer getPlanHoursFrom() {
			return planHoursFrom;
		}

		public void setPlanHoursFrom(Integer planHoursFrom) {
			this.planHoursFrom = planHoursFrom;
		}

		public Integer getPlanHoursTo() {
			return planHoursTo;
		}

		public void setPlanHoursTo(Integer planHoursTo) {
			this.planHoursTo = planHoursTo;
		}

		public String getLimitedHoursYn() {
			return limitedHoursYn;
		}

		public void setLimitedHoursYn(String limitedHoursYn) {
			this.limitedHoursYn = limitedHoursYn;
		}

		public String getLimitedNetworksYn() {
			return limitedNetworksYn;
		}

		public void setLimitedNetworksYn(String limitedNetworksYn) {
			this.limitedNetworksYn = limitedNetworksYn;
		}

		public String getBndlWithSpYn() {
			return bndlWithSpYn;
		}

		public void setBndlWithSpYn(String bndlWithSpYn) {
			this.bndlWithSpYn = bndlWithSpYn;
		}

		public String getGroupsAllowed() {
			return groupsAllowed;
		}

		public void setGroupsAllowed(String groupsAllowed) {
			this.groupsAllowed = groupsAllowed;
		}

		public String getZoneBasedVipPlanFlagYn() {
			return zoneBasedVipPlanFlagYn;
		}

		public void setZoneBasedVipPlanFlagYn(String zoneBasedVipPlanFlagYn) {
			this.zoneBasedVipPlanFlagYn = zoneBasedVipPlanFlagYn;
		}
	}

	

		public static class PlanGroup {

		    private String servicePlanType;

		    private Map<String, Map<String, Object>> types;

		    private Map<String, String> defaults;

		    public String getServicePlanType() {
		        return servicePlanType;
		    }

		    public void setServicePlanType(String servicePlanType) {
		        this.servicePlanType = servicePlanType;
		    }

		    public Map<String, Map<String, Object>> getTypes() {
		        return types;
		    }

		    public void setTypes(Map<String, Map<String, Object>> types) {
		        this.types = types;
		    }

		    public Map<String, String> getDefaults() {
		        return defaults;
		    }

		    public void setDefaults(Map<String, String> defaults) {
		        this.defaults = defaults;
		    }
		}
	    
	    
	    
	    
	    
	public static class TypeConfig {
		private Integer typeOfService;
		private String allowMtc;
		private String allowMoc;
		private String allowNldMo;
		private String allowIldMo;
		private String allowData;
		private String allowNtnlRmData;
		private String allowIntRmData;
		private String ratingType;
		private String limitedNetworksYn;
		private String groupsAllowed;
		private String zoneBasedVipPlanFlagYn;

		public Integer getTypeOfService() {
			return typeOfService;
		}

		public void setTypeOfService(Integer typeOfService) {
			this.typeOfService = typeOfService;
		}

		public String getAllowMtc() {
			return allowMtc;
		}

		public void setAllowMtc(String allowMtc) {
			this.allowMtc = allowMtc;
		}

		public String getAllowMoc() {
			return allowMoc;
		}

		public void setAllowMoc(String allowMoc) {
			this.allowMoc = allowMoc;
		}

		public String getAllowNldMo() {
			return allowNldMo;
		}

		public void setAllowNldMo(String allowNldMo) {
			this.allowNldMo = allowNldMo;
		}

		public String getAllowIldMo() {
			return allowIldMo;
		}

		public void setAllowIldMo(String allowIldMo) {
			this.allowIldMo = allowIldMo;
		}

		public String getAllowData() {
			return allowData;
		}

		public void setAllowData(String allowData) {
			this.allowData = allowData;
		}

		public String getAllowNtnlRmData() {
			return allowNtnlRmData;
		}

		public void setAllowNtnlRmData(String allowNtnlRmData) {
			this.allowNtnlRmData = allowNtnlRmData;
		}

		public String getAllowIntRmData() {
			return allowIntRmData;
		}

		public void setAllowIntRmData(String allowIntRmData) {
			this.allowIntRmData = allowIntRmData;
		}

		public String getRatingType() {
			return ratingType;
		}

		public void setRatingType(String ratingType) {
			this.ratingType = ratingType;
		}

		public String getLimitedNetworksYn() {
			return limitedNetworksYn;
		}

		public void setLimitedNetworksYn(String limitedNetworksYn) {
			this.limitedNetworksYn = limitedNetworksYn;
		}

		public String getGroupsAllowed() {
			return groupsAllowed;
		}

		public void setGroupsAllowed(String groupsAllowed) {
			this.groupsAllowed = groupsAllowed;
		}

		public String getZoneBasedVipPlanFlagYn() {
			return zoneBasedVipPlanFlagYn;
		}

		public void setZoneBasedVipPlanFlagYn(String zoneBasedVipPlanFlagYn) {
			this.zoneBasedVipPlanFlagYn = zoneBasedVipPlanFlagYn;
		}
	}
}