package com.smartmeeting.domain.validation;

import com.smartmeeting.domain.dto.EventRequest;
import com.smartmeeting.domain.enums.EventType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

/**
 * Enforces that meeting-scoped events always carry a {@code meetingId}.
 */
public class MeetingEventValidator implements ConstraintValidator<ValidMeetingEvent, EventRequest> {

    private static final Set<EventType> MEETING_SCOPED = Set.of(
            EventType.MEETING_STARTED,
            EventType.MEETING_ENDED
    );

    @Override
    public boolean isValid(EventRequest request, ConstraintValidatorContext context) {
        if (request == null || request.type() == null) {
            return true; // field-level @NotNull handles null type
        }
        if (MEETING_SCOPED.contains(request.type())) {
            boolean valid = request.meetingId() != null && !request.meetingId().isBlank();
            if (!valid) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        "meetingId must not be blank for event type: " + request.type()
                ).addPropertyNode("meetingId").addConstraintViolation();
            }
            return valid;
        }
        return true;
    }
}
