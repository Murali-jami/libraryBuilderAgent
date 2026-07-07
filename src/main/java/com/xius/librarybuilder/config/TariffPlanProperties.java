package com.xius.librarybuilder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;



@Component
@ConfigurationProperties(prefix = "telecom.tariff-plan")
public class TariffPlanProperties {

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

    public Integer getValidityDays() {
        return validityDays;
    }

    public void setValidityDays(Integer validityDays) {
        this.validityDays = validityDays;
    }

    private Long networkId;

    private String aspType;

    private Integer validityDays;
}
