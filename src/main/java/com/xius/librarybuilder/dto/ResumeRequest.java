package com.xius.librarybuilder.dto;

import java.util.Map;

import lombok.Data;

@Data
public class ResumeRequest {

    private String sessionId;

    // private String answer;
    private Map<String,Object> additionalInputs;

    // Generated on the frontend per-send (see requestManager.js) so the
    // backend and frontend agree on an id for /api/workflow/cancel/{id}.
    private String requestId;
}
