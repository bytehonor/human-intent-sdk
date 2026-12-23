package com.bytehonor.sdk.intent.human.resolver;

import com.bytehonor.sdk.intent.human.matcher.IntentMatcher;
import com.bytehonor.sdk.intent.human.model.IntentAnswer;
import com.bytehonor.sdk.intent.human.model.IntentInput;
import com.bytehonor.sdk.intent.human.model.IntentSession;
import com.bytehonor.sdk.intent.human.model.RecognizerContext;

/**
 * 意图解析器：声明匹配规则并给出答复。
 */
public interface IntentResolver {

    /**
     * 是否隐藏：隐藏的意图不展示在"你会什么"能力列表中。
     */
    boolean hidden();

    IntentMatcher matcher();

    IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context);
}
