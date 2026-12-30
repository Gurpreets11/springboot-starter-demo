package com.gurpreet.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"com.gurpreet.demo.user.entity", "com.gurpreet.demo.product.entity", "com.gurpreet.authstarter.entity"})
@EnableJpaRepositories(basePackages = {"com.gurpreet.demo.user.repository", "com.gurpreet.demo.product.repository", "com.gurpreet.authstarter.repository"})
public class StarterDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(StarterDemoApplication.class, args);
    }
}
