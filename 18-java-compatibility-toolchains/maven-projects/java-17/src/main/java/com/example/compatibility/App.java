package com.example.compatibility;

public class App {

    public static void main(String[] args) {
        System.out.println("Java Compatibility Lab");
        System.out.println("Target version: Java 17");
        System.out.println("Runtime version: " + System.getProperty("java.version"));
        System.out.println("Java vendor: " + System.getProperty("java.vendor"));
    }
}
