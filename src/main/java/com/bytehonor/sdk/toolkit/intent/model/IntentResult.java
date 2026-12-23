package com.bytehonor.sdk.toolkit.intent.model;

import java.io.Serializable;

/**
 * 意图识别结果。
 */
public class IntentResult implements Serializable {

    private static final long serialVersionUID = 5281736029229466964L;

    private String query;

    private IntentResultType type;

    /**
     * 命中的解析器类名；未命中时为 null。
     */
    private String resolver;

    private IntentAnswer answer;

    private IntentSession session;

    public IntentResult() {
    }

    private IntentResult(String query, IntentResultType type, String resolver, IntentAnswer answer) {
        this.query = query;
        this.type = type;
        this.resolver = resolver;
        this.answer = answer;
    }

    public static IntentResult matched(String query, String resolver, IntentAnswer answer) {
        return new IntentResult(query, IntentResultType.MATCHED, resolver, answer);
    }

    public static IntentResult none(String query) {
        return new IntentResult(query, IntentResultType.NONE, null, IntentAnswer.of());
    }

    public static IntentResult chat(String query, String text) {
        return new IntentResult(query, IntentResultType.CHAT, null, IntentAnswer.of().text(text));
    }

    public static IntentResult ambiguous(String query, IntentAnswer answer) {
        return new IntentResult(query, IntentResultType.AMBIGUOUS, null, answer);
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public IntentResultType getType() {
        return type;
    }

    public void setType(IntentResultType type) {
        this.type = type;
    }

    public String getResolver() {
        return resolver;
    }

    public void setResolver(String resolver) {
        this.resolver = resolver;
    }

    public IntentAnswer getAnswer() {
        return answer;
    }

    public void setAnswer(IntentAnswer answer) {
        this.answer = answer;
    }

    public IntentSession getSession() {
        return session;
    }

    public void setSession(IntentSession session) {
        this.session = session;
    }
}
