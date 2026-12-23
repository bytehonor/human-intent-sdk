package com.bytehonor.sdk.intent.human.constant;

import com.bytehonor.sdk.framework.lang.core.StringKit;

/**
 * 接入平台。
 *
 * @author lijianqiang
 */
public enum IntentPlatform {

    WEIXIN_MP("weixin_mp", "微信公众号"),

    XIAOMI_AIBOX("xiaomi_aibox", "小米智能音箱"),

    XIAOMI_MOBILE("xiaomi_mobile", "小米手机小爱"),

    UNDEFINED("undefined", "未定义");

    private final String key;

    private final String label;

    IntentPlatform(String key, String label) {
        this.key = key;
        this.label = label;
    }

    public static IntentPlatform fromKey(String key) {
        if (StringKit.isEmpty(key)) {
            return UNDEFINED;
        }
        for (IntentPlatform item : values()) {
            if (item.key.equalsIgnoreCase(key)) {
                return item;
            }
        }
        return UNDEFINED;
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }
}
