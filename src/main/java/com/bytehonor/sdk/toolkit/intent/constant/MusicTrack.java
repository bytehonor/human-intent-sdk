package com.bytehonor.sdk.toolkit.intent.constant;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 内置音乐资源。
 *
 * @author lijianqiang
 */
public enum MusicTrack {

    HOAPROX_MONBET_REMIX("Hoaprox_MonBet_Remix", "https://m.bytehonor.com/res/music/Hoaprox_MonBet_Remix.mp3"),

    FRIENDSHIPS_MIX("FRIENDSHIPS_MIX", "https://m.bytehonor.com/res/music/Friendships_Original_Mix.mp3"),

    PLANET("PLANET", "https://m.bytehonor.com/res/music/PLANET.mp3"),

    HYMN_WEEKEND("HYMN_WEEKEND", "https://m.bytehonor.com/res/music/Hymn_for_the_Weekend_Mix.mp3"),

    JAPAN_GQY("JAPAN_GQY", "https://m.bytehonor.com/res/music/JAPAN_GQY.mp3"),

    JUST_LIKE("JUST_LIKE", "https://m.bytehonor.com/res/music/Just_Like_This_Mix.mp3"),

    MAI_LAJIAO("MAI_LAJIAO", "https://m.bytehonor.com/res/music/MAI_LAJIAO.mp3");

    private final String key;

    private final String url;

    MusicTrack(String key, String url) {
        this.key = key;
        this.url = url;
    }

    public static MusicTrack random() {
        MusicTrack[] tracks = values();
        return tracks[ThreadLocalRandom.current().nextInt(tracks.length)];
    }

    public String getKey() {
        return key;
    }

    public String getUrl() {
        return url;
    }
}
