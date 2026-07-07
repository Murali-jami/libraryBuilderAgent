package com.xius.librarybuilder.dto;


import java.util.List;


public class TariffPlanRequest {

    private String tariffPlanName;

    private Long networkId;

    public String getTariffPlanName() {
        return tariffPlanName;
    }

    public void setTariffPlanName(String tariffPlanName) {
        this.tariffPlanName = tariffPlanName;
    }

    public Long getNetworkId() {
        return networkId;
    }

    public void setNetworkId(Long networkId) {
        this.networkId = networkId;
    }

    public String getAspType() {
        return aspType;
    }

    public void setAspType(String aspType) {
        this.aspType = aspType;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public List<String> getServiceTypes() {
        return serviceTypes;
    }

    public void setServiceTypes(List<String> serviceTypes) {
        this.serviceTypes = serviceTypes;
    }

    private String aspType;

    private String endDate;

    private List<String> serviceTypes;
}
