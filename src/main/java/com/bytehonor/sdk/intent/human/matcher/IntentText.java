package com.bytehonor.sdk.intent.human.matcher;

import java.util.HashSet;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.constant.CharConstants;
import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.text.TextRemover;
import com.bytehonor.sdk.framework.lang.text.TextSlicer;
import com.bytehonor.sdk.framework.lang.text.TextSplitter;
import com.bytehonor.sdk.framework.lang.util.PatternKit;

/**
 * 查询文本的归一化与切词。
 */
public final class IntentText {

    private static final int MIN_WORD_LENGTH = 1;

    private static final int CHINESE_MAX_LENGTH = 4;

    private IntentText() {
    }

    /**
     * 只保留英文、汉字、数字与空格；中文与非中文的边界补一个空格。
     *
     * @param text 原始文本
     * @return 归一化后的文本
     */
    public static String normalize(String text) {
        text = TextRemover.removeHttp(text);
        text = TextRemover.replaceNonNormalWithBlank(text);
        if (StringKit.isEmpty(text)) {
            return "";
        }
        int length = text.length();
        char[] source = text.toCharArray();
        char[] target = new char[length * 2];
        int at = 0;
        for (int i = 0; i < length; i++) {
            if (PatternKit.isNormalChar(source[i])) {
                if (i > 0 && needBlank(source[i - 1], source[i])) {
                    target[at++] = CharConstants.BLANK;
                }
                target[at++] = source[i];
                continue;
            }
            target[at++] = CharConstants.BLANK;
        }
        return new String(target, 0, at);
    }

    /**
     * 切词：英文与数字按空格自然分割；汉字块超过 4 个字时重新切成不超过 4 字的字块。
     *
     * @param text 原始文本
     * @return 词集合
     */
    public static Set<String> words(String text) {
        text = normalize(text);
        if (StringKit.isEmpty(text)) {
            return new HashSet<>();
        }
        Set<String> raws = TextSplitter.toSet(text, CharConstants.BLANK);
        Set<String> result = new HashSet<>(raws.size() * 10);
        Set<String> chineseWords = new HashSet<>(raws.size() * 10);
        for (String raw : raws) {
            if (raw.length() < MIN_WORD_LENGTH) {
                continue;
            }
            if (PatternKit.isLetter(raw)) {
                result.add(raw.toLowerCase());
                continue;
            }
            if (PatternKit.isNumber(raw)) {
                result.add(raw);
                continue;
            }
            if (PatternKit.isChinese(raw)) {
                chineseWords.add(raw);
            }
        }
        for (String chinese : chineseWords) {
            if (chinese.length() < MIN_WORD_LENGTH) {
                continue;
            }
            for (String part : TextSlicer.slice(chinese, CHINESE_MAX_LENGTH)) {
                if (part.length() >= MIN_WORD_LENGTH) {
                    result.add(part);
                }
            }
        }
        return result;
    }

    private static boolean needBlank(char last, char now) {
        if (last == CharConstants.BLANK || now == CharConstants.BLANK) {
            return false;
        }
        if (PatternKit.isChineseChar(last) && PatternKit.isChineseChar(now) == false) {
            return true;
        }
        if (PatternKit.isChineseChar(last) == false && PatternKit.isChineseChar(now)) {
            return true;
        }
        return false;
    }
}
