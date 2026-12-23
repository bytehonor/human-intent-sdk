package com.bytehonor.sdk.toolkit.intent.model;

/**
 * 识别结果类型。
 */
public enum IntentResultType {

    /**
     * 唯一命中某个解析器。
     */
    MATCHED,

    /**
     * 未处理（如会话暂停期间）。
     */
    NONE,

    /**
     * 未命中任何解析器，转闲聊兜底。
     */
    CHAT,

    /**
     * 命中多个解析器，需要二次确认。
     */
    AMBIGUOUS
}
