package com.bytehonor.sdk.intent.human.resolver;

import com.bytehonor.sdk.intent.human.matcher.IntentMatcher;
import com.bytehonor.sdk.intent.human.model.IntentAnswer;
import com.bytehonor.sdk.intent.human.model.IntentInput;
import com.bytehonor.sdk.intent.human.model.IntentSession;
import com.bytehonor.sdk.intent.human.model.RecognizerContext;

public class AskAbilityIntentResolver implements IntentResolver {

    private final IntentMatcher matcher;

    public AskAbilityIntentResolver() {
        this.matcher = IntentMatcher.builder("你会什么").require("你能", "做什么").require("你会", "什么")
                .require("你有", "什么", "功能").build();
    }

    @Override
    public IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context) {
        IntentAnswer answer = IntentAnswer.of().text("你可以对我说：").text("");
        for (String label : context.getPublicLabels()) {
            answer.text(label);
        }
        return answer;
    }

    @Override
    public IntentMatcher matcher() {
        return matcher;
    }

    @Override
    public boolean hidden() {
        return true;
    }
}
