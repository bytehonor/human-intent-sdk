package com.bytehonor.sdk.intent.human.listener;

import java.util.concurrent.ExecutorService;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.framework.lang.thread.ThreadPoolBuilder;

public class IntentPoolExecutor {

    private static final String NAMED = "intent-pool-thread-";

    private final ExecutorService executor;

    private IntentPoolExecutor() {
        this.executor = ThreadPoolBuilder.single(NAMED);
    }
    
    private static class LazyHolder {
        private static IntentPoolExecutor INSTANCE = new IntentPoolExecutor();
    }

    private static IntentPoolExecutor self() {
        return LazyHolder.INSTANCE;
    }

    public static void add(IntentResultTask task) {
        Tools.requireNonNull(task, "task");
        self().executor.execute(task);
    }

}
