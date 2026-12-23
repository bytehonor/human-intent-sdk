package com.bytehonor.sdk.toolkit.intent.resolver;

import com.bytehonor.sdk.toolkit.intent.chat.ChatReplies;
import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.model.IntentAnswer;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.bytehonor.sdk.toolkit.intent.model.RecognizerContext;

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
