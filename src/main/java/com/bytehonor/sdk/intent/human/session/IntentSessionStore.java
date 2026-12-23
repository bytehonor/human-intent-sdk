package com.bytehonor.sdk.intent.human.session;

import com.bytehonor.sdk.intent.human.model.IntentSession;

/**
 * 会话存储。
 */
public interface IntentSessionStore {

    IntentSession get(String sessionId);

    void save(String sessionId, IntentSession session);
}
