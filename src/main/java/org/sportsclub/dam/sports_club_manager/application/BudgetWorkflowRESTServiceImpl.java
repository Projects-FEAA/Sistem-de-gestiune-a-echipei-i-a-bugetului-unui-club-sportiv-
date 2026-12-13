package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.BudgetCreateRequest;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.services.computation.BudgetReport;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class BudgetWorkflowRESTServiceImpl implements BudgetWorkflowRESTService {
    private final BudgetWorkflowService budgetWorkflow;
    private final BudgetReportWorkflowService reportWorkflow;
    private final AuthenticatedUserResolver actorResolver;

    public BudgetWorkflowRESTServiceImpl(BudgetWorkflowService budgetWorkflow,
                                         BudgetReportWorkflowService reportWorkflow,
                                         AuthenticatedUserResolver actorResolver) {
        this.budgetWorkflow = budgetWorkflow;
        this.reportWorkflow = reportWorkflow;
        this.actorResolver = actorResolver;
    }

    @Override
    public SeasonBudget create(BudgetCreateRequest request, Principal principal) {
        return budgetWorkflow.create(
                new Season(request.startYear(), request.endYear()),
                request.totalAmount(),
                actorResolver.resolve(principal));
    }

    @Override
    public BudgetReport report(int startYear, int endYear, Principal principal) {
        return reportWorkflow.report(
                new Season(startYear, endYear),
                actorResolver.resolve(principal));
    }
}
