package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * This annotation is what turns this simple class into a powerful
 * Spring Boot application.
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        // This is the command that starts the entire Spring framework.
        SpringApplication.run(Main.class,args);
    }
}