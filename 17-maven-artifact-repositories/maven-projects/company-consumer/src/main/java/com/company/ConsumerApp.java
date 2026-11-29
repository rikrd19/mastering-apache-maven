package com.company;

public class ConsumerApp {

    public static void main(String[] args) {

        String name = StringUtils.capitalize("maven repository");

        System.out.println("Formatted name: " + name);   // Formatted name: Maven repository
        System.out.println("Is blank: " + StringUtils.isBlank(name));  // Is blank: false
    }
}
