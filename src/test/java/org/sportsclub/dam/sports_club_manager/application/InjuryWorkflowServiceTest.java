package org.sportsclub.dam.sports_club_manager.application;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.player.Injury;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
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
class InjuryWorkflowServiceTest {
    @Autowired private InjuryWorkflowService injuryWorkflow;
    @Autowired private IPlayerRepository playerRepository;
    @Autowired private IAuditRecordRepository auditRepository;

    @Test
    void doctorCanRecordAndRecoverInjuryAndPlayerAvailabilityIsRecomputed() {
        Player player = playerRepository.save(new Player(
                TestDataSupport.uniqueName("InjuredPlayer"),
                LocalDate.of(2000, 1, 1), "Defender", TestDataSupport.uniqueJersey()));
        User doctor = new User(TestDataSupport.uniqueUsername("doc"), "hash", UserRole.DOCTOR, null);

        Injury injury = injuryWorkflow.record(
                player.getId(), "Ankle", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), doctor);
        assertEquals(PlayerStatus.UNAVAILABLE, playerRepository.findById(player.getId()).orElseThrow().getStatus());

        injuryWorkflow.recover(player.getId(), injury.getId(), doctor);
        assertEquals(PlayerStatus.ACTIVE, playerRepository.findById(player.getId()).orElseThrow().getStatus());

        var audits = auditRepository.findAll();
        assertTrue(audits.stream().anyMatch(
                r -> injury.getId().equals(r.getEntityId()) && r.getAction() == AuditAction.INJURY_RECORDED));
        assertTrue(audits.stream().anyMatch(
                r -> injury.getId().equals(r.getEntityId()) && r.getAction() == AuditAction.INJURY_RECOVERED));
    }
}
