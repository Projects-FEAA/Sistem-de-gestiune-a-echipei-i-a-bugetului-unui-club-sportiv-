package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.UserView;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;

import java.util.UUID;

public interface UserWorkflowService {
    UserView create(String username, String rawPassword, UserRole role, UUID playerId, User actor);
    UserView find(UUID id, User actor);
}
