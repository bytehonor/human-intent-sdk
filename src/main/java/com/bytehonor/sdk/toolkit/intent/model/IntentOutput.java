package com.bytehonor.sdk.toolkit.intent.model;

import java.io.Serializable;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 答复中的一条输出：文本或音频地址。
 */
public class IntentOutput implements Serializable {

    private static final long serialVersionUID = -364312310080158140L;

    public enum OutputType {

        TEXT,

        AUDIO
    }

    private final OutputType type;

    private final String value;

    private IntentOutput(OutputType type, String value) {
        this.type = Tools.requireNonNull(type, "type");
        this.value = Tools.requireNonNull(value, "value");
    }

    public static IntentOutput text(String value) {
        return new IntentOutput(OutputType.TEXT, value);
    }

    public static IntentOutput audio(String value) {
        return new IntentOutput(OutputType.AUDIO, value);
    }

    public OutputType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }
}
