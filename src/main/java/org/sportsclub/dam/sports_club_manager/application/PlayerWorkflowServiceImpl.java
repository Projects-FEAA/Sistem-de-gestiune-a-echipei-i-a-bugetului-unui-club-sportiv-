package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerView;
import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.sportsclub.dam.sports_club_manager.services.audit.IAuditService;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PlayerWorkflowServiceImpl implements PlayerWorkflowService {
    private final IPlayerRepository players;
    private final IPlayerEntityFactory factory;
    private final IDomainValidationService validation;
    private final RoleAuthorizationService authorization;
    private final IAuditService audit;

    public PlayerWorkflowServiceImpl(IPlayerRepository players,
                                     IPlayerEntityFactory factory,
                                     IDomainValidationService validation,
                                     RoleAuthorizationService authorization,
                                     IAuditService audit) {
        this.players = players;
        this.factory = factory;
        this.validation = validation;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Override
    @Transactional
    public PlayerView register(String name, LocalDate birthDate, String position,
                               Integer jerseyNumber, User actor) {
        authorization.require(actor, UserRole.COACH, UserRole.MANAGER);
        Player p = factory.create(name, birthDate, position, jerseyNumber);
        validation.validate(p);
        if (jerseyNumber != null && players.existsByJerseyNumber(jerseyNumber)) {
            throw new DuplicateEntityException("Jersey number is already assigned.");
        }
        players.save(p);
        audit.record(actor, AuditAction.PLAYER_CREATED, "Player", p.getId(), "Player registered");
        return view(p);
    }

    @Override
    @Transactional
    public PlayerView update(UUID id, String name, LocalDate birthDate, String position,
                             Integer jerseyNumber, User actor) {
        authorization.require(actor, UserRole.COACH, UserRole.MANAGER);
        Player p = load(id);
        if (jerseyNumber != null && players.existsByJerseyNumberAndIdNot(jerseyNumber, id)) {
            throw new DuplicateEntityException("Jersey number is already assigned.");
        }
        Player candidate = factory.create(name, birthDate, position, jerseyNumber);
        validation.validate(candidate);
        p.updateDetails(name, birthDate, position, jerseyNumber);
        players.save(p);
        audit.record(actor, AuditAction.PLAYER_UPDATED, "Player", p.getId(), "Player details updated");
        return view(p);
    }

    @Override
    @Transactional
    public PlayerView deactivate(UUID id, User actor) {
        authorization.require(actor, UserRole.COACH, UserRole.MANAGER);
        Player p = load(id);
        p.deactivate();
        players.save(p);
        audit.record(actor, AuditAction.PLAYER_DEACTIVATED, "Player", id, "Player deactivated");
        return view(p);
    }

    @Override
    @Transactional
    public PlayerView activate(UUID id, User actor) {
        authorization.require(actor, UserRole.COACH, UserRole.MANAGER);
        Player p = load(id);
        p.activatePlayer();
        players.save(p);
        audit.record(actor, AuditAction.PLAYER_ACTIVATED, "Player", id, "Player activated");
        return view(p);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerView get(UUID id, User actor) {
        authorization.require(actor, UserRole.COACH, UserRole.MANAGER, UserRole.FINANCIAL, UserRole.DOCTOR);
        return view(load(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerView> list(User actor) {
        authorization.require(actor, UserRole.COACH, UserRole.MANAGER, UserRole.FINANCIAL, UserRole.DOCTOR);
        return players.findAll().stream().map(this::view).toList();
    }

    private Player load(UUID id) {
        return players.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Player not found: " + id));
    }

    private PlayerView view(Player p) {
        return new PlayerView(p.getId(), p.getName(), p.getBirthDate(), p.getPosition(),
                p.getJerseyNumber(), p.getStatus(), p.isAvailableForSelection(), p.hasActiveInjuries());
    }
}
