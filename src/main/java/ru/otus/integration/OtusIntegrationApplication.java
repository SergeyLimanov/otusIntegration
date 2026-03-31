package ru.otus.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.config.EnableIntegration;

/**
 * Главный класс Spring Boot приложения
 */
@SpringBootApplication
@EnableIntegration
public class OtusIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(OtusIntegrationApplication.class, args);
    }
}
