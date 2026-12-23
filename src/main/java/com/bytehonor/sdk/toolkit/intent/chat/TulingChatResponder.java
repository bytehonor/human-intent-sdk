package com.bytehonor.sdk.toolkit.intent.chat;

import com.bytehonor.sdk.api.tuling.TulingApiClient;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.text.TextRemover;

/**
 * 基于图灵 API 的闲聊应答实现。
 */
public class TulingChatResponder implements ChatResponder {

    private static final int MAX_QUERY_LENGTH = 128;

    private static final String FALLBACK = "不知道怎么回答你了";

    @Override
    public String reply(String query, String user) {
        String clear = TextRemover.removeNonChinese(query);
        if (StringKit.isEmpty(clear)) {
            return ChatReplies.randomInterjection();
        }
        if (clear.length() > MAX_QUERY_LENGTH) {
            return FALLBACK;
        }
        String answer = TulingApiClient.simpleAsk(query, user);
        if (answer == null) {
            return FALLBACK;
        }
        answer = answer.trim();
        return StringKit.isEmpty(answer) ? FALLBACK : answer;
    }
}
