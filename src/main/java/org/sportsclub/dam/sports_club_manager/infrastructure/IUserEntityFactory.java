package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;

import java.util.UUID;

public interface IUserEntityFactory {
    User create(String username, String rawPassword, UserRole role, UUID playerId);
}
