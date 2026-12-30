package com.gurpreet.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import java.net.URI;
import java.net.http.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "gurpreet.starter.rate-limit.enabled=true",
        "gurpreet.starter.rate-limit.strict-capacity=2",
        "gurpreet.starter.rate-limit.strict-refill-tokens=1",
        "gurpreet.starter.rate-limit.strict-refill-duration-seconds=3600",
        "gurpreet.starter.rate-limit.capacity=2",
        "gurpreet.starter.rate-limit.refill-tokens=1",
        "gurpreet.starter.rate-limit.refill-duration-seconds=3600"})
class RateLimitHttpIT {
    static final PostgreSQLContainer DB = new PostgreSQLContainer("postgres:17-alpine");
    static { DB.start(); }
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("DB_URL", DB::getJdbcUrl);
        r.add("DB_USERNAME", DB::getUsername);
        r.add("DB_PASSWORD", DB::getPassword);
        r.add("JWT_SECRET", () -> "test-only-secret-not-for-production-0123456789");
    }
    @LocalServerPort int port;
    final HttpClient client = HttpClient.newHttpClient();
    HttpResponse<String> send(String path, boolean post) throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
        if (post) b.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString("{}"));
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }
    void limited(HttpResponse<String> response) throws Exception {
        assertThat(response.statusCode()).isEqualTo(429);
        assertThat(Long.parseLong(response.headers().firstValue("Retry-After").orElseThrow())).isPositive();
        var body = new ObjectMapper().readTree(response.body());
        assertThat(body.path("success").asBoolean()).isFalse();
        assertThat(body.path("statusCode").asInt()).isEqualTo(429);
    }
    @Test
    void strictAndGeneralBucketsAreIndependentAndHealthIsExcluded() throws Exception {
        assertThat(send("/api/auth/login", true).statusCode()).isEqualTo(400);
        assertThat(send("/api/auth/register", true).statusCode()).isEqualTo(400);
        limited(send("/api/auth/login", true));
        assertThat(send("/api/products", false).statusCode()).isEqualTo(401);
        assertThat(send("/api/products", false).statusCode()).isEqualTo(401);
        limited(send("/api/products", false));
        for (int i=0; i<4; i++) assertThat(send("/actuator/health", false).statusCode()).isEqualTo(200);
    }
}
