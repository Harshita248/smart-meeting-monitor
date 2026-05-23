package com.smartmeeting.service;

import com.smartmeeting.domain.dto.EventRequest;
import com.smartmeeting.domain.dto.EventResponse;
import com.smartmeeting.domain.enums.EventSource;
import com.smartmeeting.domain.model.Event;
import com.smartmeeting.domain.exception.ResourceNotFoundException;
import com.smartmeeting.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);
    private static final int DEFAULT_PAGE_SIZE = 50;

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // ── Ingestion ──────────────────────────────────────────────────────────

    /**
     * Validates, persists and returns the ingested event.
     *
     * @param request validated inbound payload (Bean Validation already applied by controller)
     * @return persisted event projection
     */
    @Transactional
    public EventResponse ingest(EventRequest request) {
        Event event = Event.builder()
                .type(request.type())
                .userId(request.userId().strip())
                .meetingId(request.meetingId())
                .sessionId(request.sessionId())
                .occurredAt(request.occurredAt())
                .metadata(request.metadata() != null ? request.metadata() : java.util.Collections.emptyMap())
                .source(request.source() != null ? request.source() : EventSource.API)
                .build();

        Event saved = eventRepository.save(event);
        log.info("Event ingested: id={} type={} userId={}", saved.getId(), saved.getType(), saved.getUserId());

        return toResponse(saved);
    }

    // ── Queries ────────────────────────────────────────────────────────────

    public List<EventResponse> findByUserId(String userId) {
        return findByUserId(userId, PageRequest.of(0, DEFAULT_PAGE_SIZE));
    }

    public List<EventResponse> findByUserId(String userId, Pageable pageable) {
        return eventRepository
                .findByUserIdOrderByOccurredAtDesc(userId, pageable)
                .map(this::toResponse)
                .toList();
    }

    public List<EventResponse> findByMeetingId(String meetingId) {
        return findByMeetingId(meetingId, PageRequest.of(0, DEFAULT_PAGE_SIZE));
    }

    public List<EventResponse> findByMeetingId(String meetingId, Pageable pageable) {
        return eventRepository
                .findByMeetingIdOrderByOccurredAtAsc(meetingId, pageable)
                .map(this::toResponse)
                .toList();
    }

    public EventResponse findById(UUID id) {
        return eventRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }

    // ── Mapping ────────────────────────────────────────────────────────────

    private EventResponse toResponse(Event e) {
        return new EventResponse(
                e.getId(),
                e.getType(),
                e.getUserId(),
                e.getMeetingId(),
                e.getSessionId(),
                e.getOccurredAt(),
                e.getIngestedAt(),
                e.getMetadata(),
                e.getSource()
        );
    }
}
