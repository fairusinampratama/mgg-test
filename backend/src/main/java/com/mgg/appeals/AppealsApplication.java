package com.mgg.appeals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AppealsApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppealsApplication.class, args);
    }
}
