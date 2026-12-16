package com.example.profiles;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppTest {

    @Test
    void applicationPropertiesMatchSelectedEnvironment() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            assertNotNull(input, "application.properties must exist in the classpath");
            properties.load(input);
        }

        String expectedEnvironment = System.getProperty("expected.environment", "default");
        String expectedApiUrl = System.getProperty("expected.api.url", "http://localhost:8080");
        String expectedLoggingLevel = System.getProperty("expected.logging.level", "INFO");

        assertAll(
                "Application environment configuration",
                () -> assertEquals(
                        expectedEnvironment,
                        properties.getProperty("application.environment"),
                        "Unexpected application environment"
                ),
                () -> assertEquals(
                        expectedApiUrl,
                        properties.getProperty("application.api.url"),
                        "Unexpected API URL"
                ),
                () -> assertEquals(
                        expectedLoggingLevel,
                        properties.getProperty("application.logging.level"),
                        "Unexpected logging level"
                )
        );
    }
}