package com.sporty.event_outcome_service.controller;

import com.sporty.event_outcome_service.model.EventOutcome;
import com.sporty.event_outcome_service.service.EventOutcomeOutboxService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/event-outcomes")
@RequiredArgsConstructor
public class EventOutcomeController {

    private final EventOutcomeOutboxService outboxService;

    @PostMapping
    public ResponseEntity<Void> publishOutcome(@Valid @RequestBody EventOutcome outcome) {
        outboxService.save(outcome);
        return ResponseEntity.accepted().build();
    }
}
