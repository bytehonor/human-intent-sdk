package com.bytehonor.sdk.toolkit.intent.chat;

import com.bytehonor.sdk.framework.lang.core.StringKit;

public class DefaultChatResponder implements ChatResponder {

    @Override
    public String reply(String query, String user) {
        if (StringKit.isEmpty(query)) {
            return ChatReplies.randomInterjection();
        }
        return "收到";
    }
}
