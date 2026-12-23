package com.bytehonor.sdk.toolkit.intent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.toolkit.intent.chat.ChatResponder;
import com.bytehonor.sdk.toolkit.intent.constant.IntentPlatform;
import com.bytehonor.sdk.toolkit.intent.exception.IntentException;
import com.bytehonor.sdk.toolkit.intent.matcher.IntentMatcher;
import com.bytehonor.sdk.toolkit.intent.model.IntentAnswer;
import com.bytehonor.sdk.toolkit.intent.model.IntentInput;
import com.bytehonor.sdk.toolkit.intent.model.IntentOutput;
import com.bytehonor.sdk.toolkit.intent.model.IntentRequest;
import com.bytehonor.sdk.toolkit.intent.model.IntentResult;
import com.bytehonor.sdk.toolkit.intent.model.IntentResultType;
import com.bytehonor.sdk.toolkit.intent.model.IntentSession;
import com.bytehonor.sdk.toolkit.intent.model.RecognizerContext;
import com.bytehonor.sdk.toolkit.intent.resolver.IntentResolver;
import com.bytehonor.sdk.toolkit.intent.session.InMemoryIntentSessionStore;

class IntentRecognizerTest {

    private static final String SESSION_ID = "session-1";

    private static IntentRecognizer recognizer(ChatResponder responder) {
        return IntentRecognizer.builder().assistantName("字节荣耀").appKey("app").platform(IntentPlatform.XIAOMI_AIBOX)
                .acknowledgeQuery(true).chatResponder(responder).build();
    }

    private static IntentResolver resolver(String label, String... terms) {
        IntentMatcher matcher = IntentMatcher.builder(label).require(terms).build();
        return new IntentResolver() {
            @Override
            public boolean hidden() {
                return false;
            }

            @Override
            public IntentMatcher matcher() {
                return matcher;
            }

            @Override
            public IntentAnswer resolve(IntentInput input, IntentSession session, RecognizerContext context) {
                return IntentAnswer.of().text(label);
            }
        };
    }

    private static List<String> values(IntentResult result) {
        return result.getAnswer().getOutputs().stream().map(IntentOutput::getValue).toList();
    }

    @Test
    void testMatchedIntentAndSession() {
        IntentRecognizer recognizer = recognizer((query, user) -> "stub");

        IntentResult result = recognizer.recognize(IntentRequest.of("你是谁", SESSION_ID));

        assertEquals(IntentResultType.MATCHED, result.getType());
        assertEquals("AskNameIntentResolver", result.getResolver());
        assertEquals(List.of("我是字节荣耀"), values(result));

        IntentSession session = result.getSession();
        assertEquals(SESSION_ID, session.getSessionId());
        assertEquals("app", session.getAppKey());
        assertEquals("xiaomi_aibox", session.getPlatform());
        assertEquals(1, session.getRound());
        assertEquals("AskNameIntentResolver", session.getCurrentResolver());
        assertEquals("", session.getPreviousResolver());
    }

    @Test
    void testSessionContinuityAcrossTurns() {
        IntentRecognizer recognizer = recognizer((query, user) -> "stub");

        recognizer.recognize(IntentRequest.of("你是谁", SESSION_ID));
        IntentResult second = recognizer.recognize(IntentRequest.of("放歌", SESSION_ID));

        assertEquals(IntentResultType.MATCHED, second.getType());
        assertEquals("AskMusicIntentResolver", second.getResolver());
        IntentSession session = second.getSession();
        assertEquals(2, session.getRound());
        assertEquals("AskNameIntentResolver", session.getPreviousResolver());
        assertEquals("AskMusicIntentResolver", session.getCurrentResolver());

        List<IntentOutput> outputs = second.getAnswer().getOutputs();
        assertEquals(3, outputs.size());
        assertEquals(IntentOutput.OutputType.AUDIO, outputs.get(1).getType());
        assertTrue(outputs.get(0).getValue().contains("字节荣耀"));
    }

    @Test
    void testChatFallbackWithAcknowledgePrefix() {
        AtomicReference<String> capturedUser = new AtomicReference<>();
        IntentRecognizer recognizer = recognizer((query, user) -> {
            capturedUser.set(user);
            return "stub-answer";
        });

        IntentResult result = recognizer.recognize(IntentRequest.of("晚上吃什么", SESSION_ID));

        assertEquals(IntentResultType.CHAT, result.getType());
        assertNull(result.getResolver());
        assertEquals(List.of("你说的是“晚上吃什么”吗？嗯，stub-answer"), values(result));
        assertEquals(SESSION_ID, capturedUser.get());
        assertEquals("CHAT", result.getSession().getCurrentResolver());
        assertEquals(1, result.getSession().getRound());
    }

    @Test
    void testBlankQueryFallsBackToChat() {
        IntentRecognizer recognizer = recognizer((query, user) -> "stub-answer");

        IntentResult result = recognizer.recognize(IntentRequest.of("", SESSION_ID));

        assertEquals(IntentResultType.CHAT, result.getType());
        assertEquals(List.of("你说的是“”吗？嗯，stub-answer"), values(result));
    }

    @Test
    void testAmbiguousIntent() {
        IntentRecognizer recognizer = recognizer((query, user) -> "stub");
        recognizer.register(resolver("天气查询", "weather"));
        recognizer.register(resolver("天气提醒", "weather"));

        IntentResult result = recognizer.recognize(IntentRequest.of("weather", SESSION_ID));

        assertEquals(IntentResultType.AMBIGUOUS, result.getType());
        assertNull(result.getResolver());
        assertEquals(List.of("你是否想说:", "天气查询", "天气提醒"), values(result));
        assertEquals("AMBIGUOUS", result.getSession().getCurrentResolver());
    }

    @Test
    void testPublicLabelsKeepRegistrationOrderAndHideHiddenResolvers() {
        IntentRecognizer recognizer = recognizer((query, user) -> "stub");
        recognizer.register(resolver("自定义能力", "custom"));

        IntentResult result = recognizer.recognize(IntentRequest.of("你会什么", SESSION_ID));

        assertEquals(IntentResultType.MATCHED, result.getType());
        List<String> values = values(result);
        assertTrue(values.contains("你是谁"));
        assertTrue(values.contains("自定义能力"));
        assertFalse(values.contains("你会什么"));
        assertFalse(values.contains("收到不支持的消息类型，暂无法显示"));
        assertTrue(values.indexOf("你是谁") < values.indexOf("自定义能力"));
    }

    @Test
    void testPausedSessionReturnsNone() {
        InMemoryIntentSessionStore store = new InMemoryIntentSessionStore();
        IntentSession paused = IntentSession.of(SESSION_ID, "app", "xiaomi_aibox");
        paused.setPaused(true);
        paused.setLastActiveAt(System.currentTimeMillis());
        store.save(SESSION_ID, paused);

        IntentRecognizer recognizer = IntentRecognizer.builder().sessionStore(store).chatResponder((q, u) -> "stub")
                .build();
        IntentResult result = recognizer.recognize(IntentRequest.of("你是谁", SESSION_ID));

        assertEquals(IntentResultType.NONE, result.getType());
        assertNull(result.getResolver());
        assertEquals("NONE", result.getSession().getCurrentResolver());
        assertEquals(1, result.getSession().getRound());
        assertTrue(result.getAnswer().getOutputs().isEmpty());
    }

    @Test
    void testDuplicateLabelThrows() {
        IntentRecognizer recognizer = recognizer((query, user) -> "stub");
        recognizer.register(resolver("重复标签", "a"));

        assertThrows(IntentException.class, () -> recognizer.register(resolver("重复标签", "b")));
    }

    @Test
    void testDefaultSessionValues() {
        IntentRecognizer recognizer = IntentRecognizer.builder().chatResponder((q, u) -> "stub").build();

        IntentResult result = recognizer.recognize(IntentRequest.of("你好", SESSION_ID));

        assertEquals(IntentResultType.CHAT, result.getType());
        assertEquals("unknown", result.getSession().getAppKey());
        assertEquals("undefined", result.getSession().getPlatform());
    }

    @Test
    void testAnswerToText() {
        IntentAnswer answer = IntentAnswer.of().text("a").audio("http://u").text("b");

        assertEquals(3, answer.getOutputs().size());
        assertEquals(IntentOutput.OutputType.TEXT, answer.getOutputs().get(0).getType());
        assertEquals(IntentOutput.OutputType.AUDIO, answer.getOutputs().get(1).getType());
        assertEquals("a\r\nhttp://u\r\nb\r\n", answer.toText());
        assertEquals("", IntentAnswer.of().toText());
    }

    @Test
    void testWordsAreUnmodifiable() {
        IntentInput input = IntentInput.of("hello");
        Set<String> terms = input.getTerms();
        assertTrue(terms.contains("hello"));
        assertThrows(UnsupportedOperationException.class, () -> terms.add("x"));
    }
}
