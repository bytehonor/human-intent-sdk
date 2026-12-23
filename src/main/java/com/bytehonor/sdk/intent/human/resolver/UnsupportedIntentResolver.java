package com.bytehonor.sdk.intent.human.resolver;

import com.bytehonor.sdk.intent.human.chat.ChatReplies;
import com.bytehonor.sdk.intent.human.matcher.IntentMatcher;
import com.bytehonor.sdk.intent.human.model.IntentAnswer;
import com.bytehonor.sdk.intent.human.model.IntentInput;
import com.bytehonor.sdk.intent.human.model.IntentSession;
import com.bytehonor.sdk.intent.human.model.RecognizerContext;

/**
 * 收到平台不支持的消息类型（如表情、图片）时的兜底应答。
 */
public class UnsupportedIntentResolver implements IntentResolver {

    private final IntentMatcher matcher;

    public UnsupportedIntentResolver() {
        this.matcher = IntentMatcher.builder("收到不支持的消息类型，暂无法显示").require("收到", "不支持", "消息类型").build();
    }

    @Override
    public IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context) {
        return IntentAnswer.of().text(ChatReplies.randomInterjection());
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
