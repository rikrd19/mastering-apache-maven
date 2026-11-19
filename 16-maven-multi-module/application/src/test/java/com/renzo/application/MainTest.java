package com.renzo.application;

import com.renzo.service.GreetingService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {

    @Test
    void shouldReturnGreetingMessage() {

        GreetingService greetingService = new GreetingService();

        String result = greetingService.greet("Renzo");

        assertEquals("Hello, Renzo!", result);
    }
}
