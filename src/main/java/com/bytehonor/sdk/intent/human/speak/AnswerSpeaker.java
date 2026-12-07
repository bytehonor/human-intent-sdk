package com.bytehonor.sdk.intent.human.speak;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.intent.human.model.IntentAnswer;

public class AnswerSpeaker {

    public static String speak(IntentAnswer answer) {
        return speak(answer, new SimpleAnswerSpeaker());
    }

    public static String speak(IntentAnswer answer, AnswerSpeak speaker) {
        Tools.requireNonNull(answer, "answer");
        Tools.requireNonNull(speaker, "speaker");
        return speaker.speak(answer);
    }
}
