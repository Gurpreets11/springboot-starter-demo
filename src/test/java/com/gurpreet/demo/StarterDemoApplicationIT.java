package com.gurpreet.demo;

import com.gurpreet.demo.user.repository.UserRepository;
import com.gurpreet.authstarter.repository.RoleRepository;
import com.gurpreet.authstarter.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StarterDemoApplicationIT {
    static final PostgreSQLContainer DB = new PostgreSQLContainer("postgres:17-alpine");
    static { DB.start(); }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("DB_URL", DB::getJdbcUrl);
        registry.add("DB_USERNAME", DB::getUsername);
        registry.add("DB_PASSWORD", DB::getPassword);
        registry.add("JWT_SECRET", () -> "test-only-secret-not-for-production-0123456789");
    }

    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired AuthService authService;

    @Test
    void startsWithMigratedSchemaAndStarterBeans() {
        assertThat(users.count()).isZero();
        assertThat(roles.count()).isEqualTo(2);
        assertThat(authService).isNotNull();
    }
}
