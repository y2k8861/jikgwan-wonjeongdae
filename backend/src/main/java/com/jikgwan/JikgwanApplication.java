package com.jikgwan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class JikgwanApplication {

    public static void main(String[] args) {
        SpringApplication.run(JikgwanApplication.class, args);
    }
}
