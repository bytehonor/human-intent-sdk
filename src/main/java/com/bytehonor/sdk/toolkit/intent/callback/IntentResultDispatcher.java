package com.bytehonor.sdk.toolkit.intent.callback;

import java.util.List;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.thread.ThreadPoolBuilder;
import com.bytehonor.sdk.toolkit.intent.model.IntentResult;

/**
 * 异步分发识别结果给所有回调；单个回调异常不影响其余回调。
 */
public final class IntentResultDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(IntentResultDispatcher.class);

    private static final String THREAD_NAME = "intent-result-thread-";

    private static final ExecutorService EXECUTOR = ThreadPoolBuilder.single(THREAD_NAME);

    private IntentResultDispatcher() {
    }

    public static void dispatch(IntentResult result) {
        if (result == null) {
            LOG.warn("result null");
            return;
        }
        List<IntentCallback> callbacks = IntentCallbackRegistry.getCallbacks();
        if (CollectionKit.isEmpty(callbacks)) {
            return;
        }
        EXECUTOR.execute(() -> notifyCallbacks(result, callbacks));
    }

    private static void notifyCallbacks(IntentResult result, List<IntentCallback> callbacks) {
        for (IntentCallback callback : callbacks) {
            try {
                callback.onResult(result);
            } catch (Exception e) {
                LOG.error("notify callback error, callback:{}", callback.getClass().getName(), e);
            }
        }
    }
}
