package com.xius.librarybuilder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "telecom.bundle")
public class BundleProperties {

    /*
     * Common Defaults
     */
    private Long networkId;

    private String createdBy;

    private Integer validityDays;

    private String immediateFlag;

    /*
     * SIM / IMSI Defaults
     */
    private String simImsiFlag;

    private String includeExcludeFlag;

    private String rangeFrom;

    private String rangeTo;

    /*
     * Notification Defaults
     * Used while inserting into BNDL_MT_BUNDLE
     */
    private String activationNotificationType;

    private String expiryNotificationType;

    private Integer expiryNotificationThreshold;

    /*
     * Procedure Fields
     */
    private Integer planExpNotifThresholdHrs;

    private String zoneBasedVipPlanFlagYn;
    
}