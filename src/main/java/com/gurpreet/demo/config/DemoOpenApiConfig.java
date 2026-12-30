package com.gurpreet.demo.config;

import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class DemoOpenApiConfig {
    @Bean
    OpenApiCustomizer publicAuthOperations() {
        return api -> {
            if (api.getPaths() == null) return;
            for (String path : List.of("/api/auth/register", "/api/auth/login",
                    "/api/auth/refresh", "/api/auth/forgot-password", "/api/auth/reset-password")) {
                var item = api.getPaths().get(path);
                if (item != null && item.getPost() != null) {
                    item.getPost().setSecurity(List.of());
                }
            }
        };
    }
}
