package com.example.instadrop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InstadropApplication {
    public static void main(String[] args) {
        SpringApplication.run(InstadropApplication.class, args);
    }
}
