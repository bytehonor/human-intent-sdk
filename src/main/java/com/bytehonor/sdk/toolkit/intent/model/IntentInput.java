package com.bytehonor.sdk.toolkit.intent.model;

import java.util.Collections;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.toolkit.intent.matcher.IntentText;

/**
 * 解析后的查询输入：原文、归一化切词结果与长度。
 */
public final class IntentInput {

    private final String query;

    private final Set<String> terms;

    private final int length;

    private IntentInput(String query, Set<String> terms, int length) {
        this.query = query;
        this.terms = Collections.unmodifiableSet(terms);
        this.length = length;
    }

    public static IntentInput of(String query) {
        Tools.requireNonNull(query, "query");
        return new IntentInput(query, IntentText.terms(query), query.length());
    }

    public String getQuery() {
        return query;
    }

    public Set<String> getTerms() {
        return terms;
    }

    public int getLength() {
        return length;
    }
}
