package com.bytehonor.sdk.intent.human.speak;

import java.util.List;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.intent.human.model.IntentAnswer;
import com.bytehonor.sdk.intent.human.model.IntentOutput;

public class SimpleAnswerSpeaker implements AnswerSpeak {

    @Override
    public String speak(IntentAnswer answer) {
        List<IntentOutput> list = answer.getList();
        if (CollectionKit.isEmpty(list)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (IntentOutput item : list) {
            sb.append(item.getValue());
            sb.append("\r\n");
        }
        return sb.toString();
    }

}
