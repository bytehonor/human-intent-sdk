package com.bytehonor.sdk.toolkit.intent.session;

import java.time.Duration;

import com.bytehonor.sdk.framework.lang.cache.CacheCreator;
import com.bytehonor.sdk.framework.lang.cache.CacheRule;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.github.benmanes.caffeine.cache.Cache;

/**
 * 基于 Caffeine 的内存会话存储：写入后 4 小时过期。
 */
public class InMemoryIntentSessionStore implements IntentSessionStore {

    private static final int INITIAL_CAPACITY = 1024;

    private static final int MAX_SIZE = 1024 * INITIAL_CAPACITY;

    private static final Duration EXPIRE_AFTER_WRITE = Duration.ofHours(4L);

    private final Cache<String, IntentSession> cache;

    public InMemoryIntentSessionStore() {
        this.cache = CacheCreator.build(CacheRule.afterWrite(INITIAL_CAPACITY, MAX_SIZE, EXPIRE_AFTER_WRITE));
    }

    @Override
    public IntentSession get(String sessionId) {
        return cache.getIfPresent(sessionId);
    }

    @Override
    public void save(String sessionId, IntentSession session) {
        cache.put(sessionId, session);
    }
}
