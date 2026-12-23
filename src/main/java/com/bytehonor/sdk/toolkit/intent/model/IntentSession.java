package com.bytehonor.sdk.toolkit.intent.model;

import java.io.Serializable;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 会话状态。
 */
public class IntentSession implements Serializable {

    private static final long serialVersionUID = -1460407043271707300L;

    /**
     * 轮次，每识别一次 +1。
     */
    private int round;

    private boolean paused;

    private String sessionId;

    private String appKey;

    /**
     * 平台 key，见 {@link com.bytehonor.sdk.toolkit.intent.constant.IntentPlatform}。
     */
    private String platform;

    /**
     * 上一轮命中的解析器（或结果类型）标识。
     */
    private String previousResolver;

    /**
     * 本轮命中的解析器（或结果类型）标识。
     */
    private String currentResolver;

    /**
     * 最近活跃时间（毫秒时间戳）。
     */
    private long lastActiveAt;

    public IntentSession() {
        this.round = 0;
        this.paused = false;
        this.lastActiveAt = 0L;
        this.previousResolver = "";
        this.currentResolver = "";
        this.appKey = "";
        this.platform = "";
    }

    public static IntentSession of(String sessionId, String appKey, String platform) {
        Tools.requireNonNull(sessionId, "sessionId");

        IntentSession session = new IntentSession();
        session.setSessionId(sessionId);
        session.setAppKey(appKey);
        session.setPlatform(platform);
        return session;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getAppKey() {
        return appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getPreviousResolver() {
        return previousResolver;
    }

    public void setPreviousResolver(String previousResolver) {
        this.previousResolver = previousResolver;
    }

    public String getCurrentResolver() {
        return currentResolver;
    }

    public void setCurrentResolver(String currentResolver) {
        this.currentResolver = currentResolver;
    }

    public long getLastActiveAt() {
        return lastActiveAt;
    }

    public void setLastActiveAt(long lastActiveAt) {
        this.lastActiveAt = lastActiveAt;
    }
}
