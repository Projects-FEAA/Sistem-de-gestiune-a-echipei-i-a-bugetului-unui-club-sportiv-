package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserPersistenceTest {
    @Autowired private IUserRepository userRepository;
    @Autowired private IPlayerRepository playerRepository;

    @Test
    void userPlayerAssociationUpdateAndAuditTimestampsArePersisted() throws InterruptedException {
        Player player = playerRepository.save(new Player(
                TestDataSupport.uniqueName("AccountPlayer"),
                LocalDate.of(2002, 6, 6), "Goalkeeper", TestDataSupport.uniqueJersey()));
        String username = TestDataSupport.uniqueUsername("player");
        User user = new User(username, "bcrypt-hash", UserRole.PLAYER, player);

        userRepository.save(user);
        User loaded = userRepository.findById(user.getId()).orElseThrow();

        assertEquals(user.getId(), loaded.getId());
        assertEquals(UserRole.PLAYER, loaded.getRole());
        assertEquals(player.getId(), loaded.getPlayer().getId());
        Instant createdAt = loaded.getCreatedAt();
        assertNotNull(createdAt);
        assertNotNull(loaded.getUpdatedAt());

        Thread.sleep(15);
        String renamed = TestDataSupport.uniqueUsername("coach");
        loaded.update(renamed, null, UserRole.COACH, null);
        userRepository.save(loaded);

        User updated = userRepository.findByUsername(renamed).orElseThrow();
        assertEquals(UserRole.COACH, updated.getRole());
        assertNull(updated.getPlayer());
        assertTrue(updated.getUpdatedAt().compareTo(createdAt) >= 0);
    }
}
