package org.example;

import jakarta.ws.rs.core.MediaType;
import kong.unirest.core.Config;
import kong.unirest.core.Unirest;

public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Round4B Unirest test");

        // ws.rs
        System.out.println("Media type constant: " + MediaType.APPLICATION_JSON);

        // Unirest basic config
        Config config = Unirest.config();
        config.followRedirects(false);
        config.connectTimeout(3000);

        System.out.println("Unirest config initialized");
        System.out.println("Hello native world");
    }
}