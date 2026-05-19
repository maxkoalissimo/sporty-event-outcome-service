package com.sporty.event_outcome_service.scheduler;

import com.sporty.event_outcome_service.service.EventOutcomeOutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.outbox.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisherScheduler {

    private final EventOutcomeOutboxService outboxService;

    @Scheduled(fixedDelayString = "${app.outbox.publish-interval-ms:10000}")
    public void publishPending() {
        try {
            outboxService.publishPending();
        } catch (Exception e) {
            log.error("Outbox publish tick failed", e);
        }
    }
}
