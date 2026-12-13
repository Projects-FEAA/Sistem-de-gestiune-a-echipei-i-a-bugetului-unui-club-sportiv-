package org.sportsclub.dam.sports_club_manager.services.audit;

import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.infrastructure.IAuditRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AuditServiceImpl implements IAuditService {
    private final IAuditRecordRepository repository;

    public AuditServiceImpl(IAuditRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void record(User actor, AuditAction action, String entityType, UUID entityId, String details) {
        repository.save(new AuditRecord(
                UUID.randomUUID(),
                Instant.now(),
                actor == null ? null : actor.getId(),
                action,
                entityType,
                entityId,
                details == null ? "" : details));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditRecord> findAll() {
        return repository.findAll();
    }
}
