package com.xius.librarybuilder.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowResponse {

    private String status;

    private String message;

    private ParsedIntent intent;
    private List<String> missingFields;

    private String sessionId;

    private Object preview;

public Object getPreview() {
    return preview;
}

public void setPreview(Object preview) {
    this.preview = preview;
}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ParsedIntent getIntent() {
        return intent;
    }

    public void setIntent(ParsedIntent intent) {
        this.intent = intent;
    }

    public List<String> getMissingFields() {
    return missingFields;
}

public void setMissingFields(
        List<String> missingFields) {

    this.missingFields = missingFields;
}
public String getSessionId() {
    return sessionId;
}
public void setSessionId(String sessionId) {
    this.sessionId = sessionId;
}
}