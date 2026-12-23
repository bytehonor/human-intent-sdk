package com.bytehonor.sdk.toolkit.intent.chat;

/**
 * 闲聊兜底应答。未命中任何意图时调用。
 */
public interface ChatResponder {

    String reply(String query, String user);
}
