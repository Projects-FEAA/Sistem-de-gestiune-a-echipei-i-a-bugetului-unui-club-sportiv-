package org.sportsclub.dam.sports_club_manager.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;

import java.time.Instant;

@MappedSuperclass
@EntityListeners(AuditedEntityListener.class)
public abstract class AuditedEntity {
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public void markCreated(Instant timestamp) {
        if (createdAt == null) createdAt = timestamp;
        updatedAt = timestamp;
    }

    public void markUpdated(Instant timestamp) {
        updatedAt = timestamp;
    }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
