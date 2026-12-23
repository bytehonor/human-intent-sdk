# intent-toolkit-sdk

意图识别 SDK：解析用户文本 → 匹配意图解析器 → 回答 / 歧义确认 / 闲聊兜底，并维护会话状态。

## 用法

```java
IntentRecognizer recognizer = IntentRecognizer.builder()
        .appKey("my-app")
        .assistantName("字节荣耀")
        .platform(IntentPlatform.WEIXIN_MP)
        .acknowledgeQuery(true)
        .build();
recognizer.register(new MyCustomIntentResolver());

IntentResult result = recognizer.recognize(IntentRequest.of("你是谁", sessionId));
```

## 约定

- 意图解析器实现 `IntentResolver`：`hidden()` 为 true 的意图不展示在"你会什么"能力列表中；`resolve(...)` 返回 `IntentAnswer`（`text()` / `audio()`）。
- 匹配规则 `IntentMatcher`：`require(...)` 组内 AND、组间 OR；`forbid(...)` 命中任一即排除；`maxLength(...)` 限制输入长度。
- 会话由 `IntentSessionStore` 保存（默认 `InMemoryIntentSessionStore`，写入后 4 小时过期），可接入 Redis 等分布式存储。
- 闲聊兜底由 `ChatResponder` 提供（默认 `TulingChatResponder` 调用图灵 API）。
- 识别结果异步分发给通过 `IntentCallbackRegistry.register(...)` 注册的回调（`IntentCallback`）。
