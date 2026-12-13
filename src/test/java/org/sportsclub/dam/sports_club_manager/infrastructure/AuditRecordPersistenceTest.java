package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditRecord;
import org.sportsclub.dam.sports_club_manager.services.audit.IAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AuditRecordPersistenceTest {
    @Autowired private IAuditService auditService;
    @Autowired private IAuditRecordRepository auditRepository;

    @Test
    void auditRecordIsPersistedAndReloadedById() {
        User actor = new User(TestDataSupport.uniqueUsername("auditor"), "hash", UserRole.MANAGER, null);
        UUID targetId = UUID.randomUUID();
        String details = "Audit-" + targetId;

        auditService.record(actor, AuditAction.PLAYER_CREATED, "Player", targetId, details);

        AuditRecord persisted = auditRepository.findAll().stream()
                .filter(r -> targetId.equals(r.getEntityId()))
                .findFirst()
                .orElseThrow();

        AuditRecord reloaded = auditRepository.findById(persisted.getId()).orElseThrow();
        assertEquals(actor.getId(), reloaded.getActorId());
        assertEquals(AuditAction.PLAYER_CREATED, reloaded.getAction());
        assertEquals("Player", reloaded.getEntityType());
        assertEquals(details, reloaded.getDetails());
        assertNotNull(reloaded.getTimestamp());
    }
}
