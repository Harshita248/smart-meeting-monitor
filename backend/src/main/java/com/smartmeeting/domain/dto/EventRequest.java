package com.smartmeeting.domain.dto;

import com.smartmeeting.domain.enums.EventSource;
import com.smartmeeting.domain.enums.EventType;
import com.smartmeeting.domain.validation.ValidMeetingEvent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Map;

/**
 * Inbound payload for {@code POST /api/events}.
 *
 * <p>Example JSON payloads:
 *
 * <b>MeetingStarted:</b>
 * <pre>{@code
 * {
 *   "type": "MEETING_STARTED",
 *   "userId": "user-001",
 *   "meetingId": "meet-abc-123",
 *   "sessionId": "session-xyz",
 *   "occurredAt": "2026-05-23T10:00:00Z",
 *   "source": "WEB_APP",
 *   "metadata": {
 *     "title": "Sprint Planning Q2",
 *     "scheduledDurationMinutes": 60,
 *     "attendeeCount": 8,
 *     "platform": "Microsoft Teams"
 *   }
 * }
 * }</pre>
 *
 * <b>FocusInterrupted:</b>
 * <pre>{@code
 * {
 *   "type": "FOCUS_INTERRUPTED",
 *   "userId": "user-001",
 *   "sessionId": "focus-session-001",
 *   "occurredAt": "2026-05-23T11:32:00Z",
 *   "source": "BROWSER_EXTENSION",
 *   "metadata": {
 *     "taskName": "Review PR #45",
 *     "focusMinutes": 12,
 *     "interruptionType": "Slack notification",
 *     "severity": "MEDIUM"
 *   }
 * }
 * }</pre>
 */
@ValidMeetingEvent
public record EventRequest(

        @NotNull(message = "Event type is required")
        EventType type,

        @NotBlank(message = "User ID is required")
        @Size(max = 128, message = "User ID must not exceed 128 characters")
        String userId,

        @Size(max = 128, message = "Meeting ID must not exceed 128 characters")
        String meetingId,

        @Size(max = 128, message = "Session ID must not exceed 128 characters")
        String sessionId,

        @NotNull(message = "occurredAt timestamp is required")
        @PastOrPresent(message = "Event time cannot be in the future")
        Instant occurredAt,

        /**
         * Flexible, event-type-specific payload.
         * Keys must be strings; values may be primitives, arrays or nested objects.
         * Max recommended depth: 3 levels.
         */
        Map<String, Object> metadata,

        /**
         * Originating surface. Defaults to {@link EventSource#API} when omitted.
         */
        EventSource source

) {}
