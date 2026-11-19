package com.renzo.consumer;

import com.renzo.library.GreetingService;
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
