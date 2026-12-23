package com.bytehonor.sdk.toolkit.intent.resolver;

import java.time.LocalDate;

import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.model.IntentAnswer;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.bytehonor.sdk.toolkit.intent.model.RecognizerContext;

public class AskAgeIntentResolver implements IntentResolver {

    private static final int BIRTH_YEAR = 2018;

    private final IntentMatcher matcher;

    public AskAgeIntentResolver() {
        this.matcher = IntentMatcher.builder("你多大").require("你", "多大").require("你", "年龄").build();
    }

    @Override
    public IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context) {
        int age = LocalDate.now().getYear() - BIRTH_YEAR;
        return IntentAnswer.of().text("我今年" + age + "岁");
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
