package com.bytehonor.sdk.toolkit.intent.resolver;

import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.model.IntentAnswer;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.bytehonor.sdk.toolkit.intent.model.RecognizerContext;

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
