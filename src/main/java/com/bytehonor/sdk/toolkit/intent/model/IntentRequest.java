package com.bytehonor.sdk.toolkit.intent.model;

import java.io.Serializable;

public class IntentRequest implements Serializable {

    private static final long serialVersionUID = -7527759063863982328L;

    private String query;

    private String sessionId;

    public static IntentRequest of(String query, String sessionId) {
        IntentRequest request = new IntentRequest();
        request.setQuery(query);
        request.setSessionId(sessionId);
        return request;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
