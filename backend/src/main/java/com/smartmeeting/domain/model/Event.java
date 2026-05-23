package com.smartmeeting.domain.model;

import com.smartmeeting.domain.converter.MetadataConverter;
import com.smartmeeting.domain.enums.EventSource;
import com.smartmeeting.domain.enums.EventType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Core domain entity. Represents an immutable fact that occurred in the
 * meeting / productivity lifecycle.
 *
 * <p>Design notes:
 * <ul>
 *   <li>UUID primary key — safe for distributed ingestion, no sequential guessing.</li>
 *   <li>Metadata stored as JSON TEXT — allows per-event-type extensibility without schema changes.</li>
 *   <li>{@code occurredAt} = client-reported time; {@code ingestedAt} = server-assigned time.</li>
 *   <li>Indexes on userId, meetingId, type and occurredAt cover the primary query patterns.</li>
 * </ul>
 */
@Entity
@Table(
    name = "events",
    indexes = {
        @Index(name = "idx_events_user_id",     columnList = "user_id"),
        @Index(name = "idx_events_meeting_id",  columnList = "meeting_id"),
        @Index(name = "idx_events_type",        columnList = "type"),
        @Index(name = "idx_events_occurred_at", columnList = "occurred_at")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /** Discriminator — drives downstream routing and analytics. */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private EventType type;

    /** Owning user — all queries are user-scoped first. */
    @Column(name = "user_id", nullable = false, length = 128)
    private String userId;

    /** Present for MEETING_STARTED / MEETING_ENDED events. */
    @Column(name = "meeting_id", length = 128)
    private String meetingId;

    /** Groups related events (e.g. one Pomodoro cycle). */
    @Column(name = "session_id", length = 128)
    private String sessionId;

    /** Client-reported timestamp of when the event actually happened. */
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    /** Server-assigned timestamp set automatically by JPA Auditing. */
    @CreatedDate
    @Column(name = "ingested_at", nullable = false, updatable = false)
    private Instant ingestedAt;

    /** Event-type-specific payload — flexible without schema migrations. */
    @Convert(converter = MetadataConverter.class)
    @Column(name = "metadata", columnDefinition = "TEXT")
    private Map<String, Object> metadata;

    /** Originating client surface. */
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 30)
    private EventSource source;
}
