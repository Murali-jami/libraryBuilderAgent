package com.xius.librarybuilder.dto;

public class ApprovalRequest {

    private String sessionId;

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

    public String getSessionId() {
        return sessionId;
    }
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    public Boolean getApproved() {
        return approved;
    }
    public void setApproved(Boolean approved) {
        this.approved = approved;
    }
}
