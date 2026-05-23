package com.smartmeeting.repository;

import com.smartmeeting.domain.enums.EventType;
import com.smartmeeting.domain.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

    /** All events for a user, newest first — primary feed query. */
    Page<Event> findByUserIdOrderByOccurredAtDesc(String userId, Pageable pageable);

    /** Timeline view for a single meeting, oldest first. */
    Page<Event> findByMeetingIdOrderByOccurredAtAsc(String meetingId, Pageable pageable);

    /** Filter by user + event type (e.g. all FOCUS_STARTED for a user). */
    Page<Event> findByUserIdAndTypeOrderByOccurredAtDesc(String userId, EventType type, Pageable pageable);

    /** Count events of a given type for a user within a time window — used by fatigue scorer. */
    long countByUserIdAndTypeAndOccurredAtBetween(
            String userId, EventType type, Instant from, Instant to);

    /** Aggregate meeting durations per user in a window — analytics query. */
    @Query("""
            SELECT e FROM Event e
            WHERE e.userId = :userId
              AND e.type IN :types
              AND e.occurredAt BETWEEN :from AND :to
            ORDER BY e.occurredAt ASC
            """)
    Page<Event> findByUserIdAndTypeInAndOccurredAtBetween(
            @Param("userId") String userId,
            @Param("types") java.util.Collection<EventType> types,
            @Param("from")  Instant from,
            @Param("to")    Instant to,
            Pageable pageable);
}
