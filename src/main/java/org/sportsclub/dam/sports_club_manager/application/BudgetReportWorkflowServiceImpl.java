package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.sportsclub.dam.sports_club_manager.services.computation.BudgetReport;
import org.sportsclub.dam.sports_club_manager.services.computation.IBudgetReportComputationService;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetReportWorkflowServiceImpl implements BudgetReportWorkflowService {
    private final ISeasonBudgetRepository budgets;
    private final IBudgetReportComputationService computation;
    private final RoleAuthorizationService authorization;

    public BudgetReportWorkflowServiceImpl(ISeasonBudgetRepository budgets,
                                           IBudgetReportComputationService computation,
                                           RoleAuthorizationService authorization) {
        this.budgets = budgets;
        this.computation = computation;
        this.authorization = authorization;
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetReport report(Season season, User actor) {
        authorization.require(actor, UserRole.MANAGER, UserRole.FINANCIAL);
        return computation.compute(budgets.findBySeason(season)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found for season " + season)));
    }
}
