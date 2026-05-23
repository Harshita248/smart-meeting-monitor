package com.smartmeeting.domain.dto;

import java.time.Instant;

public record HealthResponse(
        String status,
        String version,
        String environment,
        Instant timestamp,
        SystemInfo system
) {
    public record SystemInfo(
            String javaVersion,
            long uptimeSeconds,
            long totalMemoryMb,
            long freeMemoryMb,
            int availableProcessors
    ) {}
}
