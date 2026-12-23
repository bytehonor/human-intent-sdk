package com.bytehonor.sdk.intent.human.chat;

/**
 * 闲聊兜底应答。未命中任何意图时调用。
 */
public interface ChatResponder {

    String reply(String query, String user);
}
