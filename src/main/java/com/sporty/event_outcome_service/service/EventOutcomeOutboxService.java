package com.sporty.event_outcome_service.service;

import com.sporty.event_outcome_service.entity.EventOutcomeOutboxEntry;
import com.sporty.event_outcome_service.model.EventOutcome;
import com.sporty.event_outcome_service.repository.EventOutcomeOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventOutcomeOutboxService {

    private static final int BATCH_SIZE = 100;
    private static final long PUBLISH_TIMEOUT_SECONDS = 10;

    private final EventOutcomeOutboxRepository repository;
    private final EventOutcomePublisher publisher;

    @Transactional
    public void save(EventOutcome outcome) {
        EventOutcomeOutboxEntry entry = new EventOutcomeOutboxEntry();
        entry.setEventId(outcome.eventId());
        entry.setEventName(outcome.eventName());
        entry.setEventWinnerId(outcome.eventWinnerId());
        entry.setCreatedAt(Instant.now());
        repository.save(entry);
        log.debug("Saved outbox entry for eventId={}", outcome.eventId());
    }

    @Transactional
    public void publishPending() {
        List<EventOutcomeOutboxEntry> claimed = repository.lockPending(BATCH_SIZE);
        if (claimed.isEmpty()) {
            return;
        }
        log.debug("Claimed {} outbox entries", claimed.size());

        for (EventOutcomeOutboxEntry entry : claimed) {
            EventOutcome outcome = new EventOutcome(
                    entry.getEventId(),
                    entry.getEventName(),
                    entry.getEventWinnerId()
            );
            try {
                SendResult<String, EventOutcome> result = publisher.publish(outcome)
                        .get(PUBLISH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                entry.setPublishedAt(Instant.now());
                log.info("Published outbox id={} eventId={} to {}-{}@{}",
                        entry.getId(), outcome.eventId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted while publishing outbox id={}, stopping batch", entry.getId());
                break;
            } catch (Exception e) {
                log.error("Failed to publish outbox id={}, will retry on next tick", entry.getId(), e);
            }
        }
    }
}
