package com.smartmeeting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SmartMeetingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartMeetingApplication.class, args);
    }
}
