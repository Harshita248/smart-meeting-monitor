package com.smartmeeting.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;

/**
 * Handles STOMP messages routed through the in-memory broker.
 *
 * Client → /app/meeting.join  → broadcasts to /topic/meeting.participants
 * Client → /app/meeting.leave → broadcasts to /topic/meeting.participants
 * Server → user-specific      → /queue/fatigue-alert
 */
@Controller
public class MeetingWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MeetingWebSocketHandler.class);

    private final SimpMessagingTemplate messagingTemplate;

    public MeetingWebSocketHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/meeting.join")
    @SendTo("/topic/meeting.participants")
    public MeetingEvent handleJoin(MeetingEvent event) {
        log.info("User '{}' joined meeting '{}'", event.userId(), event.meetingId());
        return new MeetingEvent(event.userId(), event.meetingId(), "JOINED", Instant.now());
    }

    @MessageMapping("/meeting.leave")
    @SendTo("/topic/meeting.participants")
    public MeetingEvent handleLeave(MeetingEvent event) {
        log.info("User '{}' left meeting '{}'", event.userId(), event.meetingId());
        return new MeetingEvent(event.userId(), event.meetingId(), "LEFT", Instant.now());
    }

    /**
     * Push a fatigue alert directly to a specific user's private queue.
     * Called by the fatigue-scoring service (Phase 2).
     */
    public void broadcastFatigueAlert(String userId, String meetingId, double fatigueScore) {
        FatigueAlert alert = new FatigueAlert(userId, meetingId, fatigueScore, Instant.now());
        messagingTemplate.convertAndSendToUser(userId, "/queue/fatigue-alert", alert);
        log.debug("Fatigue alert dispatched → user={} score={}", userId, fatigueScore);
    }

    // ── Records ─────────────────────────────────────────────────────────────────

    public record MeetingEvent(
            String userId,
            String meetingId,
            String action,
            Instant timestamp
    ) {}

    public record FatigueAlert(
            String userId,
            String meetingId,
            double fatigueScore,
            Instant timestamp
    ) {}
}
