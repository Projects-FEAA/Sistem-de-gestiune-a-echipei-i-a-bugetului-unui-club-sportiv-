package org.sportsclub.dam.sports_club_manager.services.audit;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_records")
public class AuditRecord {
    @Id
    private UUID id;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(name = "actor_id")
    private UUID actorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AuditAction action;

    @Column(name = "entity_type", nullable = false, length = 80)
    private String entityType;

    @Column(name = "entity_id")
    private UUID entityId;

    @Column(length = 500)
    private String details;

    protected AuditRecord() { }

    public AuditRecord(UUID id, Instant timestamp, UUID actorId, AuditAction action,
                       String entityType, UUID entityId, String details) {
        this.id = id;
        this.timestamp = timestamp;
        this.actorId = actorId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
    }

    public UUID getId() { return id; }
    public Instant getTimestamp() { return timestamp; }
    public UUID getActorId() { return actorId; }
    public AuditAction getAction() { return action; }
    public String getEntityType() { return entityType; }
    public UUID getEntityId() { return entityId; }
    public String getDetails() { return details; }
}
