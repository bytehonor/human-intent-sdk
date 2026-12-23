package com.bytehonor.sdk.toolkit.intent.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.toolkit.intent.constant.IntentPlatform;
import com.bytehonor.sdk.toolkit.intent.exception.IntentException;
import com.bytehonor.sdk.toolkit.intent.resolver.IntentResolver;

/**
 * 识别器级上下文：助手身份、平台与已注册的意图解析器。
 */
public class RecognizerContext {

    private final boolean acknowledgeQuery;

    private final String appKey;

    private final String assistantName;

    private final IntentPlatform platform;

    private final List<IntentResolver> resolvers = new ArrayList<>();

    private final Set<String> publicLabels = new LinkedHashSet<>();

    private final Set<String> hiddenLabels = new LinkedHashSet<>();

    public RecognizerContext(boolean acknowledgeQuery, String appKey, String assistantName, IntentPlatform platform) {
        this.acknowledgeQuery = acknowledgeQuery;
        this.appKey = Tools.requireNonNull(appKey, "appKey");
        this.assistantName = Tools.requireNonNull(assistantName, "assistantName");
        this.platform = Tools.requireNonNull(platform, "platform");
    }

    public boolean isAcknowledgeQuery() {
        return acknowledgeQuery;
    }

    public String getAppKey() {
        return appKey;
    }

    public String getAssistantName() {
        return assistantName;
    }

    public IntentPlatform getPlatform() {
        return platform;
    }

    public List<IntentResolver> getResolvers() {
        return Collections.unmodifiableList(resolvers);
    }

    /**
     * 对外展示的意图标签（供"你会什么"类解析器使用），保持注册顺序。
     */
    public Set<String> getPublicLabels() {
        return Collections.unmodifiableSet(publicLabels);
    }

    public void register(IntentResolver resolver) {
        Tools.requireNonNull(resolver, "resolver");
        String label = resolver.matcher().getLabel();
        if (publicLabels.contains(label) || hiddenLabels.contains(label)) {
            throw new IntentException("duplicate intent label: " + label);
        }
        resolvers.add(resolver);
        if (resolver.hidden()) {
            hiddenLabels.add(label);
        } else {
            publicLabels.add(label);
        }
    }
}
