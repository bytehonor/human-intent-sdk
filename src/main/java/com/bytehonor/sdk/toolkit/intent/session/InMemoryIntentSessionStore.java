package com.bytehonor.sdk.toolkit.intent.session;

import java.time.Duration;

import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

/**
 * 基于 Guava Cache 的内存会话存储：写入后 4 小时过期。
 */
public class InMemoryIntentSessionStore implements IntentSessionStore {

    private static final int INITIAL_CAPACITY = 1024;

    private static final int MAX_SIZE = 1024 * INITIAL_CAPACITY;

    private static final Duration EXPIRE_AFTER_WRITE = Duration.ofHours(4L);

    private static final int CONCURRENCY_LEVEL = 20;

    private final Cache<String, IntentSession> cache;

    public InMemoryIntentSessionStore() {
        this.cache = CacheBuilder.newBuilder().initialCapacity(INITIAL_CAPACITY).maximumSize(MAX_SIZE)
                .expireAfterWrite(EXPIRE_AFTER_WRITE).concurrencyLevel(CONCURRENCY_LEVEL).build();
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
