package com.gurpreet.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "gurpreet.starter.rate-limit.enabled=false")
class SecurityHttpIT {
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
    @Autowired JdbcTemplate jdbc;
    final ObjectMapper json = new ObjectMapper();
    final HttpClient client = HttpClient.newHttpClient();
    static final String PASSWORD = "test-password-123";

    JsonNode request(String method, String path, String token, Object body, int status) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        var response = client.send(builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).as("%s %s", method, path).isEqualTo(status);
        if (status == 204) { assertThat(response.body()).isEmpty(); return null; }
        JsonNode envelope = json.readTree(response.body());
        assertThat(envelope.path("statusCode").asInt()).isEqualTo(status);
        assertThat(envelope.path("success").asBoolean()).isEqualTo(status < 400);
        return envelope.path("data");
    }
    JsonNode register(String name) throws Exception {
        return request("POST", "/api/auth/register", null, Map.of("username", name, "email", name + "@example.com", "password", PASSWORD), 201);
    }
    JsonNode login(String name) throws Exception {
        return request("POST", "/api/auth/login", null, Map.of("username", name, "password", PASSWORD), 200);
    }
    @Test
    void authenticationAndProductLifecycle() throws Exception {
        request("GET", "/api/products", null, null, 401);
        request("GET", "/api/products", "invalid-token", null, 401);
        register("httpuser");
        request("POST", "/api/auth/register", null, Map.of("username", "httpuser", "email", "httpuser@example.com", "password", PASSWORD), 409);
        request("POST", "/api/auth/login", null, Map.of("username", "httpuser", "password", "wrong-password"), 401);
        var tokens = login("httpuser");
        String user = tokens.path("accessToken").asText();
        request("GET", "/api/users/me", user, null, 200);
        request("GET", "/api/users", user, null, 403);
        request("GET", "/api/products", user, null, 200);
        var product = Map.of("sku", "HTTP-1", "name", "Keyboard", "price", 12.50, "stock", 5);
        request("POST", "/api/products", user, product, 403);
        register("httpadmin");
        jdbc.update("INSERT INTO user_roles(user_id, role_id) SELECT u.id,r.id FROM users u CROSS JOIN roles r WHERE u.username=? AND r.name='ROLE_ADMIN'", "httpadmin");
        String admin = login("httpadmin").path("accessToken").asText();
        request("GET", "/api/users", admin, null, 200);
        long id = request("POST", "/api/products", admin, product, 201).path("id").asLong();
        String path = "/api/products/" + id;
        request("POST", "/api/products", admin, product, 409);
        request("POST", "/api/products", admin, Map.of("sku", "BAD", "name", "", "price", -1, "stock", -1), 400);
        request("GET", path, user, null, 200);
        request("GET", "/api/products?size=101", user, null, 400);
        request("PUT", path, user, product, 403);
        request("DELETE", path, user, null, 403);
        request("PUT", path, admin, Map.of("sku", "HTTP-1", "name", "Updated", "price", 15, "stock", 8), 200);
        request("DELETE", path, admin, null, 204);
        request("GET", path, user, null, 404);
        String oldRefresh = tokens.path("refreshToken").asText();
        var rotated = request("POST", "/api/auth/refresh", null, Map.of("refreshToken", oldRefresh), 200);
        String refresh = rotated.path("refreshToken").asText();
        assertThat(refresh).isNotBlank().isNotEqualTo(oldRefresh);
        request("POST", "/api/auth/refresh", null, Map.of("refreshToken", oldRefresh), 401);
        request("POST", "/api/auth/refresh", null, Map.of("refreshToken", refresh), 401);
        var fresh = login("httpuser");
        refresh = fresh.path("refreshToken").asText();
        request("POST", "/api/auth/logout", fresh.path("accessToken").asText(), Map.of("refreshToken", refresh), 200);
        request("POST", "/api/auth/refresh", null, Map.of("refreshToken", refresh), 401);
    }
}
