package org.sportsclub.dam.sports_club_manager.domain;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

import java.time.Instant;
import java.util.logging.Logger;

/** Adds persistence timestamps and reports entity removals to the application log. */
public class AuditedEntityListener {
    private static final Logger LOGGER =
            Logger.getLogger(AuditedEntityListener.class.getName());

    @PrePersist
    public void beforeInsert(AuditedEntity entity) {
        entity.markCreated(Instant.now());
    }

    @PreUpdate
    public void beforeUpdate(AuditedEntity entity) {
        entity.markUpdated(Instant.now());
    }

    @PreRemove
    public void beforeDelete(AuditedEntity entity) {
        LOGGER.info(() -> "Removing persisted entity " + entity.getClass().getSimpleName()
                + " created at " + entity.getCreatedAt());
    }
}
