package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerProfileView;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.exception.UnauthorizedOperationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerProfileWorkflowServiceImpl implements PlayerProfileWorkflowService {
    private final IPlayerRepository players;
    private final RoleAuthorizationService authorization;

    public PlayerProfileWorkflowServiceImpl(IPlayerRepository players,
                                            RoleAuthorizationService authorization) {
        this.players = players;
        this.authorization = authorization;
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerProfileView ownProfile(User actor) {
        authorization.require(actor, UserRole.PLAYER);
        if (actor.getPlayer() == null) {
            throw new UnauthorizedOperationException("Player account is not linked to a player.");
        }
        Player player = players.findById(actor.getPlayer().getId())
                .orElseThrow(() -> new EntityNotFoundException("Player profile not found."));
        return new PlayerProfileView(
                player.getId(), player.getName(), player.getBirthDate(),
                player.getPosition(), player.getJerseyNumber(), player.getStatus(),
                player.isAvailableForSelection(), player.getContracts());
    }
}
