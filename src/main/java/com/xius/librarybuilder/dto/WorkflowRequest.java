package com.xius.librarybuilder.dto;

import java.util.Map;

import com.xius.librarybuilder.model.ParsedIntent;

public class WorkflowRequest {

    private String prompt;

    private ParsedIntent intent;

    private Map<String,Object> additionalInputs;

    private Boolean approved;

    // Generated on the frontend per-send (see requestManager.js) so the
    // backend and frontend agree on an id for /api/workflow/cancel/{id}.
    private String requestId;

    public String getRequestId() {
        return requestId;
    }
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getPrompt() {
        return prompt;
    }
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
    public ParsedIntent getIntent() {
        return intent;
    }
    public void setIntent(ParsedIntent intent) {
        this.intent = intent;
    }
    public Map<String, Object> getAdditionalInputs() {
        return additionalInputs;
    }
    public void setAdditionalInputs(Map<String, Object> additionalInputs) {
        this.additionalInputs = additionalInputs;
    }

    public Boolean getApproved() {
        return approved;
    }
    public void setApproved(Boolean approved) {
        this.approved = approved;
    }
}
