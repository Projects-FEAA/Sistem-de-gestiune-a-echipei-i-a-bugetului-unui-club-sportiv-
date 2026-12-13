package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerView;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
public class PlayerWorkflowRESTServiceImpl implements PlayerWorkflowRESTService {
    private final PlayerWorkflowService workflow;
    private final AuthenticatedUserResolver actorResolver;

    public PlayerWorkflowRESTServiceImpl(PlayerWorkflowService workflow,
                                         AuthenticatedUserResolver actorResolver) {
        this.workflow = workflow;
        this.actorResolver = actorResolver;
    }

    @Override
    public PlayerView register(PlayerRequest request, Principal principal) {
        return workflow.register(request.name(), request.birthDate(),
                request.position(), request.jerseyNumber(), actorResolver.resolve(principal));
    }

    @Override
    public PlayerView update(UUID id, PlayerRequest request, Principal principal) {
        return workflow.update(id, request.name(), request.birthDate(),
                request.position(), request.jerseyNumber(), actorResolver.resolve(principal));
    }

    @Override
    public PlayerView deactivate(UUID id, Principal principal) {
        return workflow.deactivate(id, actorResolver.resolve(principal));
    }

    @Override
    public PlayerView activate(UUID id, Principal principal) {
        return workflow.activate(id, actorResolver.resolve(principal));
    }

    @Override
    public PlayerView get(UUID id, Principal principal) {
        return workflow.get(id, actorResolver.resolve(principal));
    }

    @Override
    public List<PlayerView> list(Principal principal) {
        return workflow.list(actorResolver.resolve(principal));
    }
}
