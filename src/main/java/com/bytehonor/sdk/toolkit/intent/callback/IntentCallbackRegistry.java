package com.bytehonor.sdk.toolkit.intent.callback;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 全局识别结果回调注册表。
 */
public final class IntentCallbackRegistry {

    private static final List<IntentCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    private IntentCallbackRegistry() {
    }

    public static void register(IntentCallback callback) {
        Tools.requireNonNull(callback, "callback");
        CALLBACKS.add(callback);
    }

    /**
     * 当前回调快照。
     */
    public static List<IntentCallback> getCallbacks() {
        return List.copyOf(CALLBACKS);
    }
}
