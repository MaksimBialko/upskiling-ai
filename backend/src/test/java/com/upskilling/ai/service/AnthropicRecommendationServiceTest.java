package com.upskilling.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.upskilling.ai.config.DialProperties;
import com.upskilling.ai.exception.RecommendationException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AnthropicRecommendationServiceTest {

    private static final String REPLY = """
            {"id":"msg_1","type":"message","role":"assistant","model":"test-model",
             "content":[{"type":"text","text":"Be calm and consistent."}],
             "stop_reason":"end_turn","stop_sequence":null,
             "usage":{"input_tokens":1,"output_tokens":1}}""";

    private static final String EMPTY_REPLY = """
            {"id":"msg_2","type":"message","role":"assistant","model":"test-model",
             "content":[],"stop_reason":"end_turn","stop_sequence":null,
             "usage":{"input_tokens":1,"output_tokens":0}}""";

    private HttpServer server;
    private final AtomicReference<String> path = new AtomicReference<>();
    private final AtomicReference<String> apiKeyHeader = new AtomicReference<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private void respond(int status, String body, long delayMillis) {
        server.createContext("/", exchange -> {
            path.set(exchange.getRequestURI().getPath());
            StringBuilder headers = new StringBuilder();
            exchange.getRequestHeaders().forEach((name, values) -> headers.append(name).append('=').append(values).append(';'));
            apiKeyHeader.set(headers.toString());
            exchange.getRequestBody().readAllBytes();
            sleep(delayMillis);
            send(exchange, status, body);
        });
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        try {
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
        } catch (IOException ignored) {
            // the client may already have timed out and closed the connection
        } finally {
            exchange.close();
        }
    }

    private AnthropicRecommendationService service(Duration timeout) {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        return new AnthropicRecommendationService(new DialProperties(baseUrl, "test-key", "test-model"), timeout);
    }

    @Test
    void parsesTextFromSuccessfulReply() {
        respond(200, REPLY, 0);

        String result = service(Duration.ofSeconds(5)).recommend("prompt");

        assertThat(result).isEqualTo("Be calm and consistent.");
        assertThat(path.get()).isEqualTo("/v1/messages");
        assertThat(apiKeyHeader.get()).as("request headers").contains("test-key").doesNotContain("MISSING");
    }

    @Test
    void serverErrorBecomesRecommendationException() {
        respond(500, "{\"type\":\"error\",\"error\":{\"type\":\"api_error\",\"message\":\"boom\"}}", 0);

        assertThatThrownBy(() -> service(Duration.ofSeconds(5)).recommend("prompt"))
                .isInstanceOf(RecommendationException.class);
    }

    @Test
    void unauthorizedBecomesRecommendationException() {
        respond(401, "{\"type\":\"error\",\"error\":{\"type\":\"authentication_error\",\"message\":\"bad key\"}}", 0);

        assertThatThrownBy(() -> service(Duration.ofSeconds(5)).recommend("prompt"))
                .isInstanceOf(RecommendationException.class);
    }

    @Test
    void emptyContentBecomesRecommendationException() {
        respond(200, EMPTY_REPLY, 0);

        assertThatThrownBy(() -> service(Duration.ofSeconds(5)).recommend("prompt"))
                .isInstanceOf(RecommendationException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void slowReplyTimesOutAsRecommendationException() {
        respond(200, REPLY, 3000);

        long start = System.nanoTime();
        assertThatThrownBy(() -> service(Duration.ofMillis(300)).recommend("prompt"))
                .isInstanceOf(RecommendationException.class);

        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(2));
    }
}
