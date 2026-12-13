package org.sportsclub.dam.sports_club_manager.service.computation;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.player.PlayerStatus;
import org.springframework.stereotype.Service;
@Service public class PlayerStatusComputationService implements PlayerStatusComputation {
 public PlayerStatus compute(Player player) { if (player.isManuallyInactive()) return PlayerStatus.INACTIVE; return player.hasActiveInjuries() ? PlayerStatus.UNAVAILABLE : PlayerStatus.ACTIVE; }
}
