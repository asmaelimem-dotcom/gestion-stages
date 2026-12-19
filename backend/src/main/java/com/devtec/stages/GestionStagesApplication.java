package com.devtec.stages;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;


@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class GestionStagesApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionStagesApplication.class, args);
    }
}
