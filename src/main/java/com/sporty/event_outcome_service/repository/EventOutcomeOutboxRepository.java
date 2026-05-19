package com.sporty.event_outcome_service.repository;

import com.sporty.event_outcome_service.entity.EventOutcomeOutboxEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventOutcomeOutboxRepository extends JpaRepository<EventOutcomeOutboxEntry, Long> {

    @Query(value = """
            SELECT * FROM event_outcome_outbox
            WHERE published_at IS NULL
            ORDER BY created_at ASC
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<EventOutcomeOutboxEntry> lockPending(@Param("batchSize") int batchSize);
}
