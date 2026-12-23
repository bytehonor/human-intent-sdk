package com.bytehonor.sdk.toolkit.intent.session;

import com.bytehonor.sdk.toolkit.intent.model.IntentSession;

/**
 * 会话存储。
 */
public interface IntentSessionStore {

    IntentSession get(String sessionId);

    void save(String sessionId, IntentSession session);
}
