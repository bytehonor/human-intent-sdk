package com.bytehonor.sdk.toolkit.intent.listener;

import java.util.List;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.thread.ThreadPoolBuilder;
import com.bytehonor.sdk.toolkit.intent.model.IntentResult;

/**
 * 异步分发识别结果给所有监听器；单个监听器异常不影响其余监听器。
 */
public final class IntentResultDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(IntentResultDispatcher.class);

    private static final String THREAD_NAME = "intent-result-thread-";

    private static final ExecutorService EXECUTOR = ThreadPoolBuilder.single(THREAD_NAME);

    private IntentResultDispatcher() {
    }

    public static void submit(IntentResult result) {
        if (result == null) {
            LOG.warn("result null");
            return;
        }
        List<IntentListener> listeners = IntentListeners.all();
        if (CollectionKit.isEmpty(listeners)) {
            return;
        }
        EXECUTOR.execute(() -> notifyListeners(result, listeners));
    }

    private static void notifyListeners(IntentResult result, List<IntentListener> listeners) {
        for (IntentListener listener : listeners) {
            try {
                listener.onResult(result);
            } catch (Exception e) {
                LOG.error("notify listener error, listener:{}", listener.getClass().getName(), e);
            }
        }
    }
}
