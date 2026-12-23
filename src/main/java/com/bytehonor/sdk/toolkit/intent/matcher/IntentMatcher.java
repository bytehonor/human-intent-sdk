package com.bytehonor.sdk.toolkit.intent.matcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.framework.lang.exception.LangFrameworkException;
import com.bytehonor.sdk.framework.lang.match.TermRule;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;

/**
 * 意图匹配规则。
 *
 * <p>
 * 规则 = 标签 + 长度上限 + 若干包含条件（{@code require}）与排除条件（{@code forbid}）。
 * 满足任意一个排除条件即不匹配；否则需满足任意一个包含条件。
 * 单个条件内各词为 AND，多个条件之间为 OR。
 * </p>
 */
public class IntentMatcher {

    /**
     * 展示用标签（用于歧义提示与能力列表）。
     */
    private final String label;

    private final int maxLength;

    private final List<TermRule> forbiddenRules;

    private final List<TermRule> requiredRules;

    private IntentMatcher(String label, int maxLength, List<TermRule> forbiddenRules, List<TermRule> requiredRules) {
        this.label = label;
        this.maxLength = maxLength;
        this.forbiddenRules = forbiddenRules;
        this.requiredRules = requiredRules;
    }

    public boolean match(IntentInput input) {
        if (input == null) {
            return false;
        }
        Set<String> terms = input.getTerms();
        if (CollectionKit.isEmpty(terms)) {
            return false;
        }
        if (input.getLength() > maxLength) {
            return false;
        }
        if (matchAny(terms, forbiddenRules)) {
            return false;
        }
        return matchAny(terms, requiredRules);
    }

    public String getLabel() {
        return label;
    }

    public List<TermRule> getForbiddenRules() {
        return forbiddenRules;
    }

    public List<TermRule> getRequiredRules() {
        return requiredRules;
    }

    @Override
    public String toString() {
        return "label:" + label + ", required:" + requiredRules.size() + ", forbidden:" + forbiddenRules.size();
    }

    private static boolean matchAny(Set<String> terms, List<TermRule> rules) {
        if (CollectionKit.isEmpty(terms) || CollectionKit.isEmpty(rules)) {
            return false;
        }
        for (TermRule rule : rules) {
            if (rule.match(terms)) {
                return true;
            }
        }
        return false;
    }

    public static Builder builder(String label) {
        return new Builder(label);
    }

    public static final class Builder {

        private final String label;

        private final List<TermRule> forbiddenRules = new ArrayList<>();

        private final List<TermRule> requiredRules = new ArrayList<>();

        private int maxLength;

        private Builder(String label) {
            this.label = Tools.requireNonNull(label, "label");
            this.maxLength = label.length() * 30;
        }

        /**
         * 查询长度上限，默认 标签长度 * 30。
         */
        public Builder maxLength(int maxLength) {
            if (maxLength < 1) {
                throw new LangFrameworkException("invalid maxLength:" + maxLength);
            }
            this.maxLength = maxLength;
            return this;
        }

        /**
         * 排除条件：满足任意一组即不匹配；组内各词为 AND。
         */
        public Builder forbid(String... terms) {
            Tools.requireNonNull(terms, "terms");
            this.forbiddenRules.add(TermRule.of(terms));
            return this;
        }

        /**
         * 包含条件：满足任意一组即匹配；组内各词为 AND。
         */
        public Builder require(String... terms) {
            Tools.requireNonNull(terms, "terms");
            this.requiredRules.add(TermRule.of(terms));
            return this;
        }

        public IntentMatcher build() {
            return new IntentMatcher(label, maxLength, forbiddenRules, requiredRules);
        }
    }
}
