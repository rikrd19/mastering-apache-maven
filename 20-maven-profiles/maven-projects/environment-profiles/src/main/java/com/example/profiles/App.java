package com.example.profiles;

import java.io.InputStream;
import java.util.Properties;

public class App {

    public static void main(String[] args) throws Exception {

        Properties properties = new Properties();

        try (InputStream input = App.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                    "application.properties not found");
            }

            properties.load(input);
        }

        System.out.println("Environment: "
                + properties.getProperty("application.environment"));

        System.out.println("API URL: "
                + properties.getProperty("application.api.url"));

        System.out.println("Logging Level: "
                + properties.getProperty("application.logging.level"));
    }
}
