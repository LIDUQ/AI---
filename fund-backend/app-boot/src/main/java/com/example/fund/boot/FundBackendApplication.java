package com.example.fund.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableCaching
@SpringBootApplication(scanBasePackages = "com.example.fund")
public class FundBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(FundBackendApplication.class, args);
    }
}
