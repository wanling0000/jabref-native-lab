package org.example;

import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.gson.Gson;

public class HelloWorld {
    public static class Person {
        public String name;
        public int age;

        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    public static void main(String[] args) throws Exception {

        System.out.println("Round2 JSON/YAML test");

        // ---------- Gson ----------
        Gson gson = new Gson();
        String json = gson.toJson(new Person("Alice", 30));
        System.out.println("Gson JSON: " + json);

        Person p = gson.fromJson(json, Person.class);
        System.out.println("Gson parsed: " + p.name);

        // ---------- Jackson JSON ----------
        ObjectMapper mapper = new ObjectMapper();
        String jacksonJson = mapper.writeValueAsString(Map.of("hello", "world"));
        System.out.println("Jackson JSON: " + jacksonJson);

        // ---------- Jackson YAML ----------
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
        String yaml = yamlMapper.writeValueAsString(Map.of("foo", "bar"));
        System.out.println("YAML output:");
        System.out.println(yaml);
    }
}