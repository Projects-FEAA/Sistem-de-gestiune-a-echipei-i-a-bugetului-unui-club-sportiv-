package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserEntityFactoryJPA implements IUserEntityFactory {
    private final PasswordEncoder passwordEncoder;
    private final IPlayerRepository playerRepository;

    public UserEntityFactoryJPA(PasswordEncoder passwordEncoder, IPlayerRepository playerRepository) {
        this.passwordEncoder = passwordEncoder;
        this.playerRepository = playerRepository;
    }

    @Override
    public User create(String username, String rawPassword, UserRole role, UUID playerId) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        Player player = playerId == null ? null : playerRepository.getReferenceById(playerId);
        return new User(username, passwordEncoder.encode(rawPassword), role, player);
    }
}
