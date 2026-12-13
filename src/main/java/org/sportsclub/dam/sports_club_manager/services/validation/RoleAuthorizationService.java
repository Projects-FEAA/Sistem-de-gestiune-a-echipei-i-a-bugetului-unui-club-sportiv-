package org.sportsclub.dam.sports_club_manager.services.validation;

import org.sportsclub.dam.sports_club_manager.domain.exception.UnauthorizedOperationException;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class RoleAuthorizationService {
    public void require(User actor, UserRole... allowedRoles) {
        if (actor == null || actor.getRole() == null ||
                Arrays.stream(allowedRoles).noneMatch(role -> role == actor.getRole())) {
            throw new UnauthorizedOperationException("The current user is not allowed to perform this operation.");
        }
    }
}
