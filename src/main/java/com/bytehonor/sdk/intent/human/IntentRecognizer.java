package com.bytehonor.sdk.intent.human;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.TimeConstants;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.intent.human.chat.ChatResponder;
import com.bytehonor.sdk.intent.human.chat.TulingChatResponder;
import com.bytehonor.sdk.intent.human.constant.IntentPlatform;
import com.bytehonor.sdk.intent.human.listener.IntentResultDispatcher;
import com.bytehonor.sdk.intent.human.matcher.IntentMatcher;
import com.bytehonor.sdk.intent.human.model.IntentAnswer;
import com.bytehonor.sdk.intent.human.model.IntentInput;
import com.bytehonor.sdk.intent.human.model.IntentRequest;
import com.bytehonor.sdk.intent.human.model.IntentResult;
import com.bytehonor.sdk.intent.human.model.IntentSession;
import com.bytehonor.sdk.intent.human.model.RecognizerContext;
import com.bytehonor.sdk.intent.human.resolver.AskAbilityIntentResolver;
import com.bytehonor.sdk.intent.human.resolver.AskAgeIntentResolver;
import com.bytehonor.sdk.intent.human.resolver.AskMusicIntentResolver;
import com.bytehonor.sdk.intent.human.resolver.AskNameIntentResolver;
import com.bytehonor.sdk.intent.human.resolver.IntentResolver;
import com.bytehonor.sdk.intent.human.resolver.UnsupportedIntentResolver;
import com.bytehonor.sdk.intent.human.session.InMemoryIntentSessionStore;
import com.bytehonor.sdk.intent.human.session.IntentSessionStore;

public final class IntentRecognizer {

    private static final Logger LOG = LoggerFactory.getLogger(IntentRecognizer.class);

    private static final String AMBIGUOUS_TIP = "你是否想说:";

    private final RecognizerContext context;

    private final IntentSessionStore sessionStore;

    private final ChatResponder chatResponder;

    private IntentRecognizer(RecognizerContext context, IntentSessionStore sessionStore, ChatResponder chatResponder) {
        this.context = Tools.requireNonNull(context, "context");
        this.sessionStore = Tools.requireNonNull(sessionStore, "sessionStore");
        this.chatResponder = Tools.requireNonNull(chatResponder, "chatResponder");
    }

    public IntentResult recognize(IntentRequest request) {
        Tools.requireNonNull(request, "request");

        IntentSession session = loadSession(request.getSessionId());
        IntentResult result = doRecognize(request, session);
        finishSession(session, result);
        return result;
    }

    public IntentRecognizer register(IntentResolver resolver) {
        Tools.requireNonNull(resolver, "resolver");

        context.register(resolver);
        return this;
    }

    private IntentSession loadSession(String sessionId) {
        Tools.requireNonNull(sessionId, "sessionId");

        IntentSession session = sessionStore.get(sessionId);
        if (session == null) {
            session = IntentSession.of(sessionId, context.getAppKey(), context.getPlatform().getKey());
        }
        session.setPreviousResolver(session.getCurrentResolver());
        session.setCurrentResolver("");

        LOG.info("session round:{}, appKey:{}, platform:{}", session.getRound(), session.getAppKey(),
                session.getPlatform());
        return session;
    }

    private void finishSession(IntentSession session, IntentResult result) {
        session.setRound(session.getRound() + 1);
        session.setCurrentResolver(resolveLabel(result));
        sessionStore.save(session.getSessionId(), session);

        result.setSession(session);
        IntentResultDispatcher.submit(result);
    }

    private IntentResult doRecognize(IntentRequest request, IntentSession session) {
        long now = System.currentTimeMillis();
        if (session.isPaused() && (now - session.getLastActiveAt() < TimeConstants.HOUR)) {
            return IntentResult.none(request.getQuery());
        }
        session.setLastActiveAt(now);
        session.setPaused(false);

        IntentInput input = IntentInput.of(request.getQuery());
        List<IntentResolver> matched = match(input);
        if (matched.isEmpty()) {
            return chat(request);
        }
        if (matched.size() > 1) {
            return IntentResult.ambiguous(request.getQuery(), ambiguousAnswer(matched));
        }

        IntentResolver resolver = matched.get(0);
        IntentAnswer answer = resolver.resolve(input, session, context);
        return IntentResult.matched(request.getQuery(), resolver.getClass().getSimpleName(), answer);
    }

    private IntentResult chat(IntentRequest request) {
        StringBuilder text = new StringBuilder();
        if (context.isAcknowledgeQuery()) {
            text.append("你说的是“").append(request.getQuery()).append("”吗？嗯，");
        }
        text.append(chatResponder.reply(request.getQuery(), request.getSessionId()));
        return IntentResult.chat(request.getQuery(), text.toString());
    }

    private static IntentAnswer ambiguousAnswer(List<IntentResolver> resolvers) {
        IntentAnswer answer = IntentAnswer.of().text(AMBIGUOUS_TIP);
        for (IntentResolver resolver : resolvers) {
            answer.text(resolver.matcher().getLabel());
        }
        return answer;
    }

    private List<IntentResolver> match(IntentInput input) {
        if (StringKit.isEmpty(input.getQuery())) {
            LOG.warn("query is empty");
            return new ArrayList<>();
        }

        List<IntentResolver> matched = new ArrayList<>();
        for (IntentResolver resolver : context.getResolvers()) {
            if (resolver.matcher().match(input)) {
                matched.add(resolver);
            }
        }
        return matched;
    }

    private static String resolveLabel(IntentResult result) {
        String resolver = result.getResolver();
        return resolver != null ? resolver : result.getType().name();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private boolean acknowledgeQuery = false;

        private String appKey = "unknown";

        private String assistantName = "unknown";

        private IntentPlatform platform = IntentPlatform.UNDEFINED;

        private IntentSessionStore sessionStore;

        private ChatResponder chatResponder;

        private Builder() {
        }

        public Builder acknowledgeQuery(boolean acknowledgeQuery) {
            this.acknowledgeQuery = acknowledgeQuery;
            return this;
        }

        public Builder appKey(String appKey) {
            Tools.requireNonNull(appKey, "appKey");
            this.appKey = appKey;
            return this;
        }

        public Builder assistantName(String assistantName) {
            Tools.requireNonNull(assistantName, "assistantName");
            this.assistantName = assistantName;
            return this;
        }

        public Builder platform(IntentPlatform platform) {
            Tools.requireNonNull(platform, "platform");
            this.platform = platform;
            return this;
        }

        public Builder sessionStore(IntentSessionStore sessionStore) {
            Tools.requireNonNull(sessionStore, "sessionStore");
            this.sessionStore = sessionStore;
            return this;
        }

        public Builder chatResponder(ChatResponder chatResponder) {
            Tools.requireNonNull(chatResponder, "chatResponder");
            this.chatResponder = chatResponder;
            return this;
        }

        public IntentRecognizer build() {
            RecognizerContext context = new RecognizerContext(acknowledgeQuery, appKey, assistantName, platform);
            IntentSessionStore store = sessionStore != null ? sessionStore : new InMemoryIntentSessionStore();
            ChatResponder responder = chatResponder != null ? chatResponder : new TulingChatResponder();
            IntentRecognizer recognizer = new IntentRecognizer(context, store, responder);
            recognizer.register(new UnsupportedIntentResolver());
            recognizer.register(new AskMusicIntentResolver());
            recognizer.register(new AskAbilityIntentResolver());
            recognizer.register(new AskNameIntentResolver());
            recognizer.register(new AskAgeIntentResolver());
            return recognizer;
        }
    }
}
