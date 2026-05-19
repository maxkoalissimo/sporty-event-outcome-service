package com.sporty.event_outcome_service.service;

import com.sporty.event_outcome_service.model.EventOutcome;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventOutcomePublisher {

    private final KafkaTemplate<String, EventOutcome> kafkaTemplate;

    @Value("${app.kafka.topics.event-outcomes}")
    private String topic;

    public CompletableFuture<SendResult<String, EventOutcome>> publish(EventOutcome outcome) {
        String key = String.valueOf(outcome.eventId());
        log.debug("Publishing event outcome to {}: {}", topic, outcome);
        return kafkaTemplate.send(topic, key, outcome);
    }
}
