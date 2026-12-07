package com.bytehonor.sdk.intent.human.listener;

import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.core.Tools;

public class IntentListenerFactory {

    private static List<IntentListener> LISTENERS = new ArrayList<IntentListener>();

    public static void add(IntentListener listener) {
        Tools.requireNonNull(listener, "listener");

        LISTENERS.add(listener);
    }

    public static List<IntentListener> list() {
        return LISTENERS;
    }
}
