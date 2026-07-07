package com.xius.librarybuilder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "telecom.default-service-plans")
public class ServicePlanProperties1 {

    private Long voice;
    private Long sms;
    private Long data;
}