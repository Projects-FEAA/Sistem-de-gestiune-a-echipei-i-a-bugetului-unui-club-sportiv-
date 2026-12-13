package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.player.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PlayerPersistenceTest {
    @Autowired private IPlayerRepository playerRepository;

    @Test
    void playerContractsInjuriesCascadeOrphanRemovalAndAuditTimestampsWork() throws InterruptedException {
        Player player = new Player(
                TestDataSupport.uniqueName("PersistencePlayer"),
                LocalDate.of(2001, 5, 10), "Defender", TestDataSupport.uniqueJersey());
        Contract keptContract = new Contract(player, ContractType.PERMANENT, null,
                new BigDecimal("1200"), BigDecimal.ZERO, LocalDate.of(2026, 7, 1), null);
        Contract removedContract = new Contract(player, ContractType.PERMANENT, null,
                new BigDecimal("900"), BigDecimal.ZERO, LocalDate.of(2026, 8, 1), null);
        player.addContract(keptContract);
        player.addContract(removedContract);
        Injury injury = new Injury(player, "Ankle", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1));
        player.addInjury(injury);

        playerRepository.save(player);
        Player loaded = playerRepository.findById(player.getId()).orElseThrow();

        assertEquals(2, loaded.getContracts().size());
        assertEquals(1, loaded.getInjuries().size());
        assertEquals(PlayerStatus.UNAVAILABLE, loaded.getStatus());
        Instant createdAt = loaded.getCreatedAt();
        assertNotNull(createdAt);
        assertNotNull(loaded.getUpdatedAt());

        Thread.sleep(15);
        loaded.updateDetails(TestDataSupport.uniqueName("UpdatedPlayer"),
                loaded.getBirthDate(), "Midfielder", loaded.getJerseyNumber());
        loaded.removeContract(removedContract.getId());
        playerRepository.save(loaded);

        Player updated = playerRepository.findById(player.getId()).orElseThrow();
        assertEquals("Midfielder", updated.getPosition());
        assertEquals(1, updated.getContracts().size());
        assertEquals(keptContract.getId(), updated.getContracts().getFirst().getId());
        assertTrue(updated.getUpdatedAt().compareTo(createdAt) >= 0);
    }
}
