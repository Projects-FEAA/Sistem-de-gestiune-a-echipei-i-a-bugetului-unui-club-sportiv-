package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IPlayerRepository extends JpaRepository<Player, UUID> {
    boolean existsByJerseyNumber(Integer jerseyNumber);
    boolean existsByJerseyNumberAndIdNot(Integer jerseyNumber, UUID excludedPlayerId);
}
