package org.sportsclub.dam.sports_club_manager.services.audit;

import org.sportsclub.dam.sports_club_manager.domain.user.User;

import java.util.List;
import java.util.UUID;

public interface IAuditService {
    void record(User actor, AuditAction action, String entityType, UUID entityId, String details);
    List<AuditRecord> findAll();
}
