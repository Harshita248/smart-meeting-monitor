package com.smartmeeting.service;

import com.smartmeeting.domain.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.time.Instant;

@Service
public class HealthService {

    @Value("${spring.profiles.active:unknown}")
    private String activeProfile;

    // Populated by Maven resource filtering from pom.xml <version>
    @Value("${info.app.version:0.1.0-SNAPSHOT}")
    private String appVersion;

    public HealthResponse getHealthStatus() {
        Runtime runtime = Runtime.getRuntime();
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();

        HealthResponse.SystemInfo systemInfo = new HealthResponse.SystemInfo(
                System.getProperty("java.version"),
                uptimeMs / 1000,
                runtime.totalMemory() / (1024 * 1024),
                runtime.freeMemory()  / (1024 * 1024),
                runtime.availableProcessors()
        );

        return new HealthResponse(
                "UP",
                appVersion,
                activeProfile,
                Instant.now(),
                systemInfo
        );
    }
}
