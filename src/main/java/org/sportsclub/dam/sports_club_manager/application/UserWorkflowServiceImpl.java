package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.UserView;
import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.exception.UnauthorizedOperationException;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.sportsclub.dam.sports_club_manager.services.audit.IAuditService;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserWorkflowServiceImpl implements UserWorkflowService {
    private final IUserRepository users;
    private final IUserEntityFactory factory;
    private final IDomainValidationService validation;
    private final RoleAuthorizationService authorization;
    private final IAuditService audit;

    public UserWorkflowServiceImpl(IUserRepository users,
                                   IUserEntityFactory factory,
                                   IDomainValidationService validation,
                                   RoleAuthorizationService authorization,
                                   IAuditService audit) {
        this.users = users;
        this.factory = factory;
        this.validation = validation;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Override
    @Transactional
    public UserView create(String username, String rawPassword, UserRole role, UUID playerId, User actor) {
        authorization.require(actor, UserRole.MANAGER);
        if (users.existsByUsername(username)) {
            throw new DuplicateEntityException("Username already exists.");
        }
        User user = factory.create(username, rawPassword, role, playerId);
        validation.validate(user);
        users.save(user);
        audit.record(actor, AuditAction.USER_CREATED, "User", user.getId(), "User created: " + username);
        return view(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserView find(UUID id, User actor) {
        if (actor == null || (actor.getRole() != UserRole.MANAGER && !actor.getId().equals(id))) {
            throw new UnauthorizedOperationException("User profile access denied.");
        }
        return view(users.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id)));
    }

    private UserView view(User user) {
        return new UserView(user.getId(), user.getUsername(), user.getRole(),
                user.getPlayer() == null ? null : user.getPlayer().getId());
    }
}
