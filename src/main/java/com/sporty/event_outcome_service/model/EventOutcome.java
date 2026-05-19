package com.sporty.event_outcome_service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EventOutcome(
        @NotNull Long eventId,
        @NotBlank String eventName,
        @NotNull Long eventWinnerId
) {
}
