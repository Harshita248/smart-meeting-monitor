package com.smartmeeting.domain.dto;

import com.smartmeeting.domain.enums.EventSource;
import com.smartmeeting.domain.enums.EventType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Outbound representation of a stored event.
 * Both timestamps are included so clients can compute ingestion lag.
 */
public record EventResponse(
        UUID id,
        EventType type,
        String userId,
        String meetingId,
        String sessionId,
        Instant occurredAt,
        Instant ingestedAt,
        Map<String, Object> metadata,
        EventSource source
) {}
