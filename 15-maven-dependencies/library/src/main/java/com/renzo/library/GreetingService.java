package com.renzo.library;

import org.apache.commons.lang3.StringUtils;

public class GreetingService {

    public String greet(String name) {
        String normalizedName = StringUtils.capitalize(name);
        return "Hello, " + normalizedName + "!";
    }
}
