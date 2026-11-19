package com.renzo.application;

import com.renzo.service.GreetingService;

public class Main {

    public static void main(String[] args) {

        GreetingService greetingService = new GreetingService();

        String message = greetingService.greet("Renzo");

        System.out.println(message);
    }
}
