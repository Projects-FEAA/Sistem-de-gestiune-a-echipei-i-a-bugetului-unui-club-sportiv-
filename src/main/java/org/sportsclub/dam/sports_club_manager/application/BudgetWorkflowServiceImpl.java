package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.sportsclub.dam.sports_club_manager.services.audit.IAuditService;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class BudgetWorkflowServiceImpl implements BudgetWorkflowService {
    private final ISeasonBudgetRepository budgets;
    private final ISeasonBudgetEntityFactory factory;
    private final RoleAuthorizationService authorization;
    private final IAuditService audit;

    public BudgetWorkflowServiceImpl(ISeasonBudgetRepository budgets,
                                     ISeasonBudgetEntityFactory factory,
                                     RoleAuthorizationService authorization,
                                     IAuditService audit) {
        this.budgets = budgets;
        this.factory = factory;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Override
    @Transactional
    public SeasonBudget create(Season season, BigDecimal totalAmount, User actor) {
        authorization.require(actor, UserRole.FINANCIAL);
        if (budgets.findBySeason(season).isPresent()) {
            throw new DuplicateEntityException("A budget already exists for season " + season);
        }
        SeasonBudget budget = factory.create(season, totalAmount);
        budgets.save(budget);
        audit.record(actor, AuditAction.BUDGET_CREATED, "SeasonBudget", budget.getId(),
                "Budget created for " + season);
        return budget;
    }
}
