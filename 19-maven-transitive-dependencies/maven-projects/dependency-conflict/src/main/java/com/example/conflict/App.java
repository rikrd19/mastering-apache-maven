package com.example.conflict;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public class App {

    public static void main(String[] args) throws Exception {
        ObjectMapper jsonMapper = new ObjectMapper();
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

        String json = "{\"name\":\"Maven\",\"version\":19}";
        String yaml = "name: Maven\nversion: 19";

        System.out.println("JSON: " + jsonMapper.readTree(json));
        System.out.println("YAML: " + yamlMapper.readTree(yaml));
    }
}
