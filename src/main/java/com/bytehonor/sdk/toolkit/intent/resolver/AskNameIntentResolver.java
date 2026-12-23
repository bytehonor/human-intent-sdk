package com.bytehonor.sdk.toolkit.intent.resolver;

import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.model.IntentAnswer;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.bytehonor.sdk.toolkit.intent.model.RecognizerContext;

public class AskNameIntentResolver implements IntentResolver {

    private final IntentMatcher matcher;

    public AskNameIntentResolver() {
        this.matcher = IntentMatcher.builder("你是谁").require("你", "是谁").require("你", "名字").require("你叫", "什么")
                .build();
    }

    @Override
    public IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context) {
        boolean called = input.getTerms().contains("叫") || input.getTerms().contains("名字");
        String verb = called ? "叫" : "是";
        return IntentAnswer.of().text("我" + verb + context.getAssistantName());
    }

    @Override
    public IntentMatcher matcher() {
        return matcher;
    }

    @Override
    public boolean hidden() {
        return false;
    }
}
