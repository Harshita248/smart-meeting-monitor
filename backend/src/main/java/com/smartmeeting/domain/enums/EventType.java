package com.smartmeeting.domain.enums;

/**
 * Canonical set of event types the platform ingests.
 * Each type maps to a specific domain transition in the meeting / productivity lifecycle.
 */
public enum EventType {

    /** A meeting session was started by a participant. */
    MEETING_STARTED,

    /** A meeting session was ended (normally or abruptly). */
    MEETING_ENDED,

    /** A user entered a focused work period (e.g. Pomodoro session). */
    FOCUS_STARTED,

    /** A focus session was interrupted before its planned end. */
    FOCUS_INTERRUPTED,

    /** A tracked task or work-item was marked complete. */
    TASK_COMPLETED
}
