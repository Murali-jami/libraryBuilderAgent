package com.xius.librarybuilder.dto;

import java.util.Map;

import lombok.Data;

@Data
public class ResumeRequest {

    private String sessionId;

    // private String answer;
    private Map<String,Object> additionalInputs;
}
