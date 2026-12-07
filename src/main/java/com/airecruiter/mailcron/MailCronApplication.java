package com.airecruiter.mailcron;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MailCronApplication {
    public static void main(String[] args) {
        SpringApplication.run(MailCronApplication.class, args);
    }
}
