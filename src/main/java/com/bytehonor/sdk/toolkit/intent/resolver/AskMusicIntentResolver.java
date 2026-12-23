package com.bytehonor.sdk.toolkit.intent.resolver;

import com.bytehonor.sdk.toolkit.intent.constant.MusicTrack;
import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.model.IntentAnswer;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.bytehonor.sdk.toolkit.intent.model.RecognizerContext;

public class AskMusicIntentResolver implements IntentResolver {

    private final IntentMatcher matcher;

    public AskMusicIntentResolver() {
        this.matcher = IntentMatcher.builder("播放音乐").require("放", "歌").require("首", "歌").require("听", "歌")
                .require("音乐").build();
    }

    @Override
    public IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context) {
        String mp3 = MusicTrack.random().getUrl();
        return IntentAnswer.of().text("好的，播放" + context.getAssistantName() + "珍藏的音乐").audio(mp3)
                .text("好听吗？记住哦，我叫" + context.getAssistantName());
    }

    @Override
    public IntentMatcher matcher() {
        return matcher;
    }

    @Override
    public boolean hidden() {
        return false;
    }
}
