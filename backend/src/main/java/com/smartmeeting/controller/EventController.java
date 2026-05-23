package com.smartmeeting.controller;

import com.smartmeeting.domain.dto.ApiResponse;
import com.smartmeeting.domain.dto.EventRequest;
import com.smartmeeting.domain.dto.EventResponse;
import com.smartmeeting.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@Tag(name = "Events", description = "Ingest and query productivity/meeting events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // ── Write ──────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(
        summary     = "Ingest a single event",
        description = "Accepts a typed productivity event, validates it, and persists it. " +
                      "MEETING_STARTED and MEETING_ENDED require a non-blank meetingId."
    )
    public ResponseEntity<ApiResponse<EventResponse>> ingest(
            @Valid @RequestBody EventRequest request) {

        EventResponse response = eventService.ingest(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Event ingested", response));
    }

    // ── Read ───────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a single event by its UUID")
    public ResponseEntity<ApiResponse<EventResponse>> getById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(ApiResponse.success(eventService.findById(id)));
    }

    @GetMapping("/user/{userId}")
    @Operation(
        summary     = "List events for a user",
        description = "Returns the most recent events for the given user, newest first. " +
                      "Use 'page' and 'size' for pagination."
    )
    public ResponseEntity<ApiResponse<List<EventResponse>>> getUserEvents(
            @PathVariable
            @Parameter(description = "The user identifier", example = "user-001")
            String userId,

            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {

        List<EventResponse> events = eventService.findByUserId(
                userId,
                PageRequest.of(page, Math.min(size, 200))   // cap at 200 per page
        );
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/meeting/{meetingId}")
    @Operation(
        summary     = "List events for a meeting",
        description = "Returns events belonging to a meeting session, in chronological order."
    )
    public ResponseEntity<ApiResponse<List<EventResponse>>> getMeetingEvents(
            @PathVariable
            @Parameter(description = "The meeting identifier", example = "meet-abc-123")
            String meetingId,

            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {

        List<EventResponse> events = eventService.findByMeetingId(
                meetingId,
                PageRequest.of(page, Math.min(size, 200))
        );
        return ResponseEntity.ok(ApiResponse.success(events));
    }
}
