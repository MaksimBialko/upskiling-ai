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
import org.springframework.stereotype.Service;

@Service
public class AnthropicRecommendationService implements RecommendationProvider {

    private static final Logger log = LoggerFactory.getLogger(AnthropicRecommendationService.class);
    private static final long MAX_TOKENS = 1024L;

    private final AnthropicClient client;
    private final String model;

    public AnthropicRecommendationService(DialProperties properties) {
        this.client = AnthropicOkHttpClient.builder()
                .baseUrl(properties.baseUrl())
                .apiKey(properties.apiKey())
                .timeout(Duration.ofSeconds(60))
                .build();
        this.model = properties.model();
    }

    @Override
    public String recommend(String prompt) {
        Message message;
        try {
            message = client.messages().create(MessageCreateParams.builder()
                    .model(model)
                    .maxTokens(MAX_TOKENS)
                    .addUserMessage(prompt)
                    .build());
        } catch (RuntimeException e) {
            log.error("DIAL call failed: {}", e.toString());
            throw new RecommendationException("LLM call failed", e);
        }

        String text = message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .collect(Collectors.joining())
                .trim();
        if (text.isEmpty()) {
            throw new RecommendationException("LLM returned an empty response");
        }
        return text;
    }
}
