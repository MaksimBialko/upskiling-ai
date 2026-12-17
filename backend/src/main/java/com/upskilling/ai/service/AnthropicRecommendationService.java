package com.upskilling.ai.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.upskilling.ai.config.DialProperties;
import com.upskilling.ai.exception.RecommendationException;
import java.time.Duration;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnthropicRecommendationService implements RecommendationProvider {

    private static final Logger log = LoggerFactory.getLogger(AnthropicRecommendationService.class);
    private static final long MAX_TOKENS = 1024L;
    static final Duration TIMEOUT = Duration.ofSeconds(60);

    private final AnthropicClient client;
    private final String model;

    @Autowired
    public AnthropicRecommendationService(DialProperties properties) {
        this(properties, TIMEOUT);
    }

    AnthropicRecommendationService(DialProperties properties, Duration timeout) {
        this.client = AnthropicOkHttpClient.builder()
                .baseUrl(properties.baseUrl())
                .apiKey(properties.apiKey())
                .timeout(timeout)
                .maxRetries(0)
                .build();
        this.model = properties.model();
    }

    @Override
    public String recommend(String prompt) {
        log.info("LLM call started: model={}, promptChars={}", model, prompt.length());
        long startedAt = System.nanoTime();

        String text;
        try {
            Message message = client.messages().create(MessageCreateParams.builder()
                    .model(model)
                    .maxTokens(MAX_TOKENS)
                    .addUserMessage(prompt)
                    .build());
            text = message.content().stream()
                    .flatMap(block -> block.text().stream())
                    .map(textBlock -> textBlock.text())
                    .collect(Collectors.joining())
                    .trim();
        } catch (RuntimeException e) {
            log.warn("LLM call failed after {} ms: {}", elapsedMs(startedAt), e.toString());
            throw new RecommendationException("LLM call failed", e);
        }

        if (text.isEmpty()) {
            log.warn("LLM call returned an empty reply after {} ms", elapsedMs(startedAt));
            throw new RecommendationException("LLM returned an empty response");
        }

        log.info("LLM call succeeded in {} ms: replyChars={}", elapsedMs(startedAt), text.length());
        log.debug("LLM reply:\n{}", text);
        return text;
    }

    private static long elapsedMs(long startedAtNanos) {
        return Duration.ofNanos(System.nanoTime() - startedAtNanos).toMillis();
    }
}
