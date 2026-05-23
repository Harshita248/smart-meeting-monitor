package com.smartmeeting.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Class-level constraint that enforces {@code meetingId} is present
 * whenever the event type belongs to the MEETING family.
 */
@Documented
@Constraint(validatedBy = MeetingEventValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidMeetingEvent {

    String message() default "meetingId is required for MEETING_STARTED and MEETING_ENDED events";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
