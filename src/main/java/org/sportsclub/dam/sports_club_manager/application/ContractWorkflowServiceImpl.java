package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.exception.InsufficientBudgetException;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractStatus;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.sportsclub.dam.sports_club_manager.services.audit.IAuditService;
import org.sportsclub.dam.sports_club_manager.services.computation.IContractCostComputationService;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ContractWorkflowServiceImpl implements ContractWorkflowService {
    private final IPlayerRepository players;
    private final ISeasonBudgetRepository budgets;
    private final IDomainValidationService validation;
    private final RoleAuthorizationService authorization;
    private final IContractCostComputationService costs;
    private final IAuditService audit;

    public ContractWorkflowServiceImpl(IPlayerRepository players,
                                       ISeasonBudgetRepository budgets,
                                       IDomainValidationService validation,
                                       RoleAuthorizationService authorization,
                                       IContractCostComputationService costs,
                                       IAuditService audit) {
        this.players = players;
        this.budgets = budgets;
        this.validation = validation;
        this.authorization = authorization;
        this.costs = costs;
        this.audit = audit;
    }

    private Player player(UUID id) {
        return players.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Player not found: " + id));
    }

    private Contract contract(Player p, UUID id) {
        return p.getContracts().stream().filter(c -> c.getId().equals(id)).findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Contract not found: " + id));
    }

    @Override
    @Transactional
    public Contract propose(UUID playerId, ContractType type, String origin, BigDecimal salary,
                            BigDecimal fee, LocalDate start, LocalDate end, User actor) {
        authorization.require(actor, UserRole.MANAGER);
        Player p = player(playerId);
        Contract c = new Contract(p, type, origin, salary, fee, start, end);
        validation.validate(c);
        p.addContract(c);
        players.save(p);
        audit.record(actor, AuditAction.CONTRACT_PROPOSED, "Contract", c.getId(),
                "Contract proposal created");
        return c;
    }

    @Override
    @Transactional
    public Contract activate(UUID playerId, UUID contractId, Season season, User actor) {
        authorization.require(actor, UserRole.MANAGER);
        Player p = player(playerId);
        Contract c = contract(p, contractId);
        validation.validate(c);
        if (p.getContracts().stream().anyMatch(
                other -> !other.getId().equals(c.getId()) && other.getStatus() == ContractStatus.ACTIVE)) {
            throw new BusinessRuleViolationException("Player already has an active contract.");
        }
        SeasonBudget budget = budgets.findBySeason(season)
                .orElseThrow(() -> new EntityNotFoundException("No budget defined for season " + season));
        BigDecimal cost = costs.activationCost(c);
        if (cost.compareTo(budget.getRemaining()) > 0) {
            throw new InsufficientBudgetException("Annual salary plus transfer fee exceeds remaining budget.");
        }
        c.activate();
        players.save(p);
        audit.record(actor, AuditAction.CONTRACT_ACTIVATED, "Contract", c.getId(),
                "Activation cost checked: " + cost);
        return c;
    }

    @Override
    @Transactional
    public Contract expire(UUID playerId, UUID contractId, User actor) {
        authorization.require(actor, UserRole.MANAGER);
        Player p = player(playerId);
        Contract c = contract(p, contractId);
        c.expire();
        players.save(p);
        audit.record(actor, AuditAction.CONTRACT_EXPIRED, "Contract", c.getId(), "Contract expired");
        return c;
    }

    @Override
    @Transactional
    public Contract terminate(UUID playerId, UUID contractId, User actor) {
        authorization.require(actor, UserRole.MANAGER);
        Player p = player(playerId);
        Contract c = contract(p, contractId);
        c.terminate();
        players.save(p);
        audit.record(actor, AuditAction.CONTRACT_TERMINATED, "Contract", c.getId(),
                "Contract terminated");
        return c;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> findContracts(UUID playerId, User actor) {
        authorization.require(actor, UserRole.MANAGER, UserRole.FINANCIAL);
        return List.copyOf(player(playerId).getContracts());
    }
}
