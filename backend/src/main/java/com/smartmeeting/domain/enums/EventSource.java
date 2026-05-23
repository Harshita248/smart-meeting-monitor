package com.smartmeeting.domain.enums;

/**
 * Origin surface that produced the event.
 * Enables per-source analytics and trust-level filtering.
 */
public enum EventSource {
    WEB_APP,
    MOBILE_APP,
    CALENDAR_INTEGRATION,
    BROWSER_EXTENSION,
    API
}
