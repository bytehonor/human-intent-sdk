package com.bytehonor.sdk.toolkit.intent.chat;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 简短语气词回复。
 */
public final class ChatReplies {

    private static final List<String> INTERJECTIONS = List.of("呵", "嗯", "哦", "咦");

    private ChatReplies() {
    }

    public static String randomInterjection() {
        return INTERJECTIONS.get(ThreadLocalRandom.current().nextInt(INTERJECTIONS.size()));
    }
}
