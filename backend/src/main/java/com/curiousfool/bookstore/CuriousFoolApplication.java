package com.curiousfool.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for CuriousFool BookStore application.
 * Spring Boot auto-configures JPA, Web MVC, Security, etc.
 */
@SpringBootApplication
public class CuriousFoolApplication {

    public static void main(String[] args) {
        SpringApplication.run(CuriousFoolApplication.class, args);
    }
}
