package com.smartmeeting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class EventControllerTest {

    @Autowired MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // ── Happy-path tests ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/events — MEETING_STARTED → 201 with id")
    void ingest_meetingStarted_returns201() throws Exception {
        var body = Map.of(
                "type",        "MEETING_STARTED",
                "userId",      "user-001",
                "meetingId",   "meet-abc-123",
                "sessionId",   "session-xyz",
                "occurredAt",  Instant.now().toString(),
                "source",      "WEB_APP",
                "metadata",    Map.of(
                        "title",                    "Sprint Planning Q2",
                        "scheduledDurationMinutes", 60,
                        "attendeeCount",            8,
                        "platform",                 "Microsoft Teams"
                )
        );

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.type").value("MEETING_STARTED"))
                .andExpect(jsonPath("$.data.userId").value("user-001"))
                .andExpect(jsonPath("$.data.meetingId").value("meet-abc-123"))
                .andExpect(jsonPath("$.data.ingestedAt").exists());
    }

    @Test
    @DisplayName("POST /api/events — FOCUS_STARTED (no meetingId) → 201")
    void ingest_focusStarted_noMeetingId_returns201() throws Exception {
        var body = Map.of(
                "type",       "FOCUS_STARTED",
                "userId",     "user-001",
                "sessionId",  "focus-session-001",
                "occurredAt", Instant.now().toString(),
                "source",     "BROWSER_EXTENSION",
                "metadata",   Map.of("taskName", "Review PR #45", "targetMinutes", 25)
        );

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.type").value("FOCUS_STARTED"));
    }

    @Test
    @DisplayName("POST /api/events — TASK_COMPLETED → source defaults to API when omitted")
    void ingest_sourceDefaultsToApi() throws Exception {
        var body = Map.of(
                "type",       "TASK_COMPLETED",
                "userId",     "user-002",
                "occurredAt", Instant.now().toString(),
                "metadata",   Map.of("taskName", "Write unit tests", "durationMinutes", 30)
        );

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.source").value("API"));
    }

    // ── Validation tests ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/events — MEETING_STARTED without meetingId → 400")
    void ingest_meetingStarted_missingMeetingId_returns400() throws Exception {
        var body = Map.of(
                "type",       "MEETING_STARTED",
                "userId",     "user-001",
                "occurredAt", Instant.now().toString()
                // meetingId intentionally omitted
        );

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/events — missing userId → 400")
    void ingest_missingUserId_returns400() throws Exception {
        var body = Map.of(
                "type",       "FOCUS_STARTED",
                "occurredAt", Instant.now().toString()
        );

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/events — future occurredAt → 400")
    void ingest_futureTimestamp_returns400() throws Exception {
        var body = Map.of(
                "type",       "FOCUS_STARTED",
                "userId",     "user-001",
                "occurredAt", Instant.now().plusSeconds(3600).toString()
        );

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    // ── Query tests ─────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/events/user/{userId} → 200 with list")
    void getUserEvents_returns200() throws Exception {
        mockMvc.perform(get("/api/events/user/user-001")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /api/events/meeting/{meetingId} → 200 with list")
    void getMeetingEvents_returns200() throws Exception {
        mockMvc.perform(get("/api/events/meeting/meet-abc-123")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }
}
