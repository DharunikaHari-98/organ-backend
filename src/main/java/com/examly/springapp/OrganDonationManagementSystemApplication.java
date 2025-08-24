package com.examly.springapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling

@SpringBootApplication
public class OrganDonationManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrganDonationManagementSystemApplication.class, args);
    }
}
