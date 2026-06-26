package com.example.dearnativeagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DearNativeAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(DearNativeAgentApplication.class, args);
    }
}
