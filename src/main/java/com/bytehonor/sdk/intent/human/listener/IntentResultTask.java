package com.bytehonor.sdk.intent.human.listener;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.thread.SafeTask;
import com.bytehonor.sdk.intent.human.model.IntentResult;

public class IntentResultTask extends SafeTask {
    
    private static final Logger LOG = LoggerFactory.getLogger(IntentResultTask.class);

    private final IntentResult result;
    
    private IntentResultTask(IntentResult result) {
        this.result = result;
    }
    
    @Override
    public void handle() {
        List<IntentListener> listeners = IntentListenerFactory.list();
        if (CollectionKit.isEmpty(listeners)) {
            return;
        }
        for (IntentListener listener : listeners) {
            listener.chain(result);
        }
    }
    
    public static void submit(IntentResult result) {
        if (result == null) {
            LOG.warn("result null");
            return;
        }
        IntentPoolExecutor.add(new IntentResultTask(result));
    }

}
