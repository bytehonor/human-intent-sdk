package com.bytehonor.sdk.intent.human.matcher;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.constant.CharConstants;
import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.framework.lang.exception.LangFrameworkException;
import com.bytehonor.sdk.framework.lang.match.WordFilter;
import com.bytehonor.sdk.framework.lang.text.TextSlicer;
import com.bytehonor.sdk.framework.lang.text.TextSpliter;
import com.bytehonor.sdk.framework.lang.util.PatternKit;

public class IntentMatcher {

    private static final int WORD_MIN_LENGTH = 1;

    private static final int CHINESE_MAX_LENGTH = 4;

    private final String pattern;

    private final int limit;

    /**
     * 排除的条件, 满足一组就排除 or
     */
    private final List<WordFilter> excluders;

    /**
     * 满足的条件, 满足一组就可以 or
     */
    private final List<WordFilter> includers;

    public IntentMatcher(String pattern, int limit, List<WordFilter> excluders, List<WordFilter> includers) {
        this.pattern = pattern;
        this.limit = limit;
        this.excluders = excluders;
        this.includers = includers;
    }

    public boolean match(String text) {
        if (StringKit.isEmpty(text)) {
            return false;
        }

        return match(text.length(), words(text));
    }

    public boolean match(int length, Set<String> words) {
        if (CollectionKit.isEmpty(words)) {
            return false;
        }

        if (length > this.limit) {
            return false;
        }

        if (doMatch(words, this.excluders)) {
            return false;
        }
        return doMatch(words, this.includers);
    }

    public String getPattern() {
        return pattern;
    }

    public List<WordFilter> getExcluders() {
        return excluders;
    }

    public List<WordFilter> getIncluders() {
        return includers;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("excluders:").append(excluders.size()).append(", includers:").append(includers.size());
        return sb.toString();
    }

    /**
     * 非中文按空格自然分割, 中文超过4个字的重新切割成4字以下的字块
     * 
     * @param text
     * @return
     */
    public static Set<String> words(String text) {
        // 只保留 英文,数字,汉字,空格
        text = IntentQuery.prepare(text);
        if (StringKit.isEmpty(text)) {
            return new HashSet<String>();
        }
        Set<String> raws = TextSpliter.toSet(text, CharConstants.BLANK);
        int size = raws.size();
        Set<String> result = new HashSet<String>(size * 10);
        Set<String> chineseWords = new HashSet<String>(size * 10);
        for (String raw : raws) {
            if (raw.length() < WORD_MIN_LENGTH) {
                continue;
            }

            if (PatternKit.isLetter(raw)) {
                result.add(raw.toLowerCase()); // 纯英文,直接使用, 且小写
                continue;
            }
            if (PatternKit.isNumber(raw)) {
                result.add(raw); // 纯数字,直接使用
                continue;
            }
            if (PatternKit.isChinese(raw)) {
                chineseWords.add(raw); // 汉字块二次分割
                continue;
            }
        }
        if (CollectionKit.isEmpty(chineseWords) == false) {
            for (String chinese : chineseWords) {
                if (chinese.length() < WORD_MIN_LENGTH) {
                    continue;
                }
                Set<String> parts = TextSlicer.slice(chinese, CHINESE_MAX_LENGTH);
                for (String part : parts) {
                    if (part.length() < WORD_MIN_LENGTH) {
                        continue;
                    }
                    result.add(part);
                }
            }
        }
        return result;
    }

    private static boolean doMatch(Set<String> words, List<WordFilter> matchers) {
        if (CollectionKit.isEmpty(words) || CollectionKit.isEmpty(matchers)) {
            return false;
        }

        for (WordFilter matcher : matchers) {
            if (matcher.match(words)) {
                return true;
            }
        }
        return false;
    }

    public static Builder builder(String pattern) {
        return new Builder(pattern);
    }

    public static class Builder {

        private final String pattern;

        private int limit;

        private final List<WordFilter> excluders;

        private final List<WordFilter> includers;

        private Builder(String pattern) {
            Tools.requireNonNull(pattern, "pattern");
            this.pattern = pattern;
            this.limit = pattern.length() * 30;
            this.excluders = new ArrayList<WordFilter>();
            this.includers = new ArrayList<WordFilter>();
        }

        public Builder limit(int limit) {
            if (limit < 1) {
                throw new LangFrameworkException("invalid limit:" + limit);
            }

            this.limit = limit;
            return this;
        }

        public Builder exclude(String... words) {
            Tools.requireNonNull(words, "words");

            this.excluders.add(WordFilter.of(words));
            return this;
        }

        public Builder include(String... words) {
            Tools.requireNonNull(words, "words");

            this.includers.add(WordFilter.of(words));
            return this;
        }

        public IntentMatcher build() {
            return new IntentMatcher(pattern, limit, excluders, includers);
        }
    }
}
