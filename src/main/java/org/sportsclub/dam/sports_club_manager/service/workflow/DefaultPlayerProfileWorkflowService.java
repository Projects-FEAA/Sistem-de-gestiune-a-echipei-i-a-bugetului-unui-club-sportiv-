package org.sportsclub.dam.sports_club_manager.service.workflow;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.service.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
@Service public class DefaultPlayerProfileWorkflowService implements PlayerProfileWorkflowService {
 private final IPlayerRepository players; private final RoleAuthorizationService authorization;
 public DefaultPlayerProfileWorkflowService(IPlayerRepository players,RoleAuthorizationService authorization) { this.players=players; this.authorization=authorization; }
 @Override public PlayerProfileView ownProfile(User actor) {
  authorization.require(actor,UserRole.PLAYER);
  if (actor.getPlayer() == null) throw new org.sportsclub.dam.sports_club_manager.domain.exception.UnauthorizedOperationException("Player account is not linked to a player.");
  Player player=players.findById(actor.getPlayer().getId()).orElseThrow(()->new EntityNotFoundException("Player profile not found."));
  return new PlayerProfileView(player.getId(),player.getName(),player.getBirthDate(),player.getPosition(),player.getJerseyNumber(),player.getStatus(),player.isAvailableForSelection(),player.getContracts());
 }
}
