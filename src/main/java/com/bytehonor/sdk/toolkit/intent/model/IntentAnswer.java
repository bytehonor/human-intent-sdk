package com.bytehonor.sdk.toolkit.intent.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 意图答复，由多条文本/音频输出组成。
 */
public class IntentAnswer implements Serializable {

    private static final long serialVersionUID = 4943674754872794906L;

    private List<IntentOutput> outputs;

    public IntentAnswer() {
        this.outputs = new ArrayList<>();
    }

    public static IntentAnswer of() {
        return new IntentAnswer();
    }

    public IntentAnswer text(String text) {
        return add(IntentOutput.text(text));
    }

    public IntentAnswer audio(String url) {
        return add(IntentOutput.audio(url));
    }

    public IntentAnswer add(IntentOutput output) {
        Tools.requireNonNull(output, "output");
        outputs.add(output);
        return this;
    }

    public List<IntentOutput> getOutputs() {
        return outputs;
    }

    public void setOutputs(List<IntentOutput> outputs) {
        this.outputs = outputs;
    }

    /**
     * 将所有输出按行拼接为纯文本，每行以 CRLF 结尾。
     */
    public String toText() {
        if (CollectionKit.isEmpty(outputs)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (IntentOutput output : outputs) {
            sb.append(output.getValue()).append("\r\n");
        }
        return sb.toString();
    }
}
