package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.ExpenseTransactionRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.IncomeTransactionRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerExpenseTransactionRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.ReverseTransactionRequest;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.Transaction;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class TransactionWorkflowRESTServiceImpl implements TransactionWorkflowRESTService {
    private final TransactionWorkflowService workflow;
    private final AuthenticatedUserResolver actorResolver;

    public TransactionWorkflowRESTServiceImpl(TransactionWorkflowService workflow,
                                              AuthenticatedUserResolver actorResolver) {
        this.workflow = workflow;
        this.actorResolver = actorResolver;
    }

    @Override
    public Transaction recordIncome(IncomeTransactionRequest request, Principal principal) {
        return workflow.recordIncome(
                new Season(request.startYear(), request.endYear()),
                request.category(), request.amount(), request.date(), request.description(),
                actorResolver.resolve(principal));
    }

    @Override
    public Transaction recordExpense(ExpenseTransactionRequest request, Principal principal) {
        return workflow.recordExpense(
                new Season(request.startYear(), request.endYear()),
                request.category(), request.amount(), request.date(), request.description(),
                actorResolver.resolve(principal));
    }

    @Override
    public Transaction recordPlayerExpense(PlayerExpenseTransactionRequest request, Principal principal) {
        return workflow.recordPlayerExpense(
                new Season(request.startYear(), request.endYear()),
                request.playerId(), request.amount(), request.date(), request.description(),
                actorResolver.resolve(principal));
    }

    @Override
    public Transaction reverse(ReverseTransactionRequest request, Principal principal) {
        return workflow.reverse(
                new Season(request.startYear(), request.endYear()),
                request.transactionId(),
                actorResolver.resolve(principal));
    }
}
