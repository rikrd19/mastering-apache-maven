package com.renzo.service;

import com.renzo.common.GreetingFormatter;

public class GreetingService {

    private final GreetingFormatter formatter = new GreetingFormatter();

    public String greet(String name) {
        return formatter.format(name);
    }
}
