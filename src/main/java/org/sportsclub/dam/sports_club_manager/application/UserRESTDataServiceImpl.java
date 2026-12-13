package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.UserRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.UserView;
import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Transactional
@PreAuthorize("hasRole('MANAGER')")
public class UserRESTDataServiceImpl implements UserRESTDataService {
    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IPlayerRepository playerRepository;

    @Autowired
    private IUserEntityFactory userFactory;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IDomainValidationService validation;

    @Override
    @Transactional(readOnly = true)
    public List<UserView> list() {
        return userRepository.findAll().stream().map(this::toView).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserView getById(UUID id) {
        return toView(findEntity(id));
    }

    @Override
    public UserView create(UserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateEntityException("Username already exists.");
        }
        User user = userFactory.create(request.username(), request.password(),
                request.role(), request.playerId());
        validation.validate(user);
        return toView(userRepository.save(user));
    }

    @Override
    public UserView update(UUID id, UserRequest request) {
        User existing = findEntity(id);
        userRepository.findByUsername(request.username())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateEntityException("Username already exists.");
                });
        Player player = request.playerId() == null
                ? null
                : playerRepository.getReferenceById(request.playerId());
        String encoded = request.password() == null || request.password().isBlank()
                ? null
                : passwordEncoder.encode(request.password());
        existing.update(request.username(), encoded, request.role(), player);
        validation.validate(existing);
        return toView(userRepository.save(existing));
    }

    @Override
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found: " + id);
        }
        userRepository.deleteById(id);
    }

    private User findEntity(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    private UserView toView(User user) {
        return new UserView(user.getId(), user.getUsername(), user.getRole(),
                user.getPlayer() == null ? null : user.getPlayer().getId());
    }
}
