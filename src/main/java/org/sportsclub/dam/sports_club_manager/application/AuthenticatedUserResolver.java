package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.exception.UnauthorizedOperationException;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
public class AuthenticatedUserResolver {
    private final IUserRepository userRepository;

    public AuthenticatedUserResolver(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User resolve(Principal principal) {
        if (principal == null || principal.getName() == null) {
            throw new UnauthorizedOperationException("Authentication is required.");
        }
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new UnauthorizedOperationException(
                        "Authenticated user not found: " + principal.getName()));
    }
}
