package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SpringBoot4ExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBoot4ExampleApplication.class, args);
    }
}
