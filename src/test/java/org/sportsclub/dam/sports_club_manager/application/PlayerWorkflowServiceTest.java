package org.sportsclub.dam.sports_club_manager.application;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerView;
import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.player.PlayerStatus;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IAuditRecordRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PlayerWorkflowServiceTest {
    @Autowired private PlayerWorkflowService playerWorkflow;
    @Autowired private IPlayerRepository playerRepository;
    @Autowired private IAuditRecordRepository auditRepository;

    @Test
    void coachCanCreateUpdateAndTogglePlayerWhileDuplicateJerseyIsRejected() {
        User coach = new User(TestDataSupport.uniqueUsername("coach"), "hash", UserRole.COACH, null);
        int jersey = TestDataSupport.uniqueJersey();

        PlayerView created = playerWorkflow.register(
                TestDataSupport.uniqueName("Player"), LocalDate.of(2000, 1, 1), "Forward", jersey, coach);
        assertTrue(created.availableForSelection());
        assertEquals(PlayerStatus.ACTIVE, playerRepository.findById(created.id()).orElseThrow().getStatus());

        assertThrows(DuplicateEntityException.class, () -> playerWorkflow.register(
                TestDataSupport.uniqueName("Other"), LocalDate.of(2001, 1, 1), "Defender", jersey, coach));

        PlayerView updated = playerWorkflow.update(
                created.id(), TestDataSupport.uniqueName("Updated"), LocalDate.of(2000, 1, 1),
                "Midfielder", jersey, coach);
        assertEquals("Midfielder", updated.position());

        PlayerView deactivated = playerWorkflow.deactivate(created.id(), coach);
        assertEquals(PlayerStatus.INACTIVE, deactivated.status());

        assertTrue(auditRepository.findAll().stream()
                .anyMatch(r -> created.id().equals(r.getEntityId()) && r.getAction() == AuditAction.PLAYER_CREATED));
    }
}
