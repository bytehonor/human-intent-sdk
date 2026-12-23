package com.bytehonor.sdk.intent.human.model;

import java.util.Collections;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.intent.human.matcher.IntentText;

/**
 * 解析后的查询输入：原文、归一化切词结果与长度。
 */
public final class IntentInput {

    private final String query;

    private final Set<String> words;

    private final int length;

    private IntentInput(String query, Set<String> words, int length) {
        this.query = query;
        this.words = Collections.unmodifiableSet(words);
        this.length = length;
    }

    public static IntentInput of(String query) {
        Tools.requireNonNull(query, "query");
        return new IntentInput(query, IntentText.words(query), query.length());
    }

    public String getQuery() {
        return query;
    }

    public Set<String> getWords() {
        return words;
    }

    public int getLength() {
        return length;
    }
}
