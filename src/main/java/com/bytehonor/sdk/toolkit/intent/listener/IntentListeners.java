package com.bytehonor.sdk.toolkit.intent.listener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 全局识别结果监听器注册表。
 */
public final class IntentListeners {

    private static final List<IntentListener> LISTENERS = new CopyOnWriteArrayList<>();

    private IntentListeners() {
    }

    public static void add(IntentListener listener) {
        Tools.requireNonNull(listener, "listener");
        LISTENERS.add(listener);
    }

    /**
     * 当前监听器快照。
     */
    public static List<IntentListener> all() {
        return List.copyOf(LISTENERS);
    }
}
