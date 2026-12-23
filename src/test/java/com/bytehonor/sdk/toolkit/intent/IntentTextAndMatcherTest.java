package com.bytehonor.sdk.toolkit.intent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.toolkit.intent.constant.MusicTrack;
import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.matcher.IntentText;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;

class IntentTextAndMatcherTest {

    @Test
    void testNormalizeInsertsBlankBetweenChineseAndAscii() {
        assertEquals("你好 abc", IntentText.normalize("你好abc"));
        assertEquals("abc 你好", IntentText.normalize("abc你好"));
        assertEquals("a 你", IntentText.normalize("a你"));
        assertEquals("", IntentText.normalize(""));
    }

    @Test
    void testWordsSplitsEnglishAndChinese() {
        Set<String> terms = IntentText.terms("播放Music");

        assertTrue(terms.contains("music"));
        assertTrue(terms.contains("播"));
        assertTrue(terms.contains("播放"));
    }

    @Test
    void testMatcherRequireAndForbid() {
        IntentMatcher matcher = IntentMatcher.builder("播放音乐").require("放", "歌").require("音乐").forbid("停止").build();

        assertTrue(matcher.match(IntentInput.of("放首歌")));
        assertTrue(matcher.match(IntentInput.of("听音乐")));
        assertFalse(matcher.match(IntentInput.of("停止放歌")));
        assertFalse(matcher.match(IntentInput.of("放")));
        assertFalse(matcher.match(null));
        assertEquals("播放音乐", matcher.getLabel());
        assertEquals(2, matcher.getRequiredRules().size());
        assertEquals(1, matcher.getForbiddenRules().size());
    }

    @Test
    void testMatcherMaxLength() {
        IntentMatcher matcher = IntentMatcher.builder("天气").require("天气").maxLength(4).build();

        assertTrue(matcher.match(IntentInput.of("天气")));
        assertFalse(matcher.match(IntentInput.of("今天天气怎么样")));
    }

    @Test
    void testMusicTrackRandomCoversAllTracks() {
        Set<MusicTrack> seen = new java.util.HashSet<>();
        for (int i = 0; i < 200; i++) {
            seen.add(MusicTrack.random());
        }
        assertTrue(seen.size() > 3, "random() should cover more than the first 3 tracks, got " + seen);
    }
}
