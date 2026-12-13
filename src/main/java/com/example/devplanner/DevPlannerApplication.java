package com.example.devplanner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DevPlannerApplication {

    public static void main(String[] args) {

        SpringApplication.run(DevPlannerApplication.class, args);
    }

}
