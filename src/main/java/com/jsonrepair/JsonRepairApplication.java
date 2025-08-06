package com.jsonrepair;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot application for JSON repair functionality
 * 
 * This application provides REST API endpoints for repairing invalid JSON documents,
 * converting the original JavaScript jsonrepair library to Java with Spring Boot.
 */
@SpringBootApplication
public class JsonRepairApplication {

    public static void main(String[] args) {
        SpringApplication.run(JsonRepairApplication.class, args);
    }
} 