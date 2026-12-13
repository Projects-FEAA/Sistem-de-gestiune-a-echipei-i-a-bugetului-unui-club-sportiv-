package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.IncomeCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.IncomeTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.PlayerExpenseTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.budget.Transaction;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.sportsclub.dam.sports_club_manager.services.audit.IAuditService;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class TransactionWorkflowServiceImpl implements TransactionWorkflowService {
    private final ISeasonBudgetRepository budgets;
    private final IPlayerRepository players;
    private final IDomainValidationService validation;
    private final RoleAuthorizationService authorization;
    private final IAuditService audit;

    public TransactionWorkflowServiceImpl(ISeasonBudgetRepository budgets,
                                          IPlayerRepository players,
                                          IDomainValidationService validation,
                                          RoleAuthorizationService authorization,
                                          IAuditService audit) {
        this.budgets = budgets;
        this.players = players;
        this.validation = validation;
        this.authorization = authorization;
        this.audit = audit;
    }

    private SeasonBudget budget(Season season) {
        return budgets.findBySeason(season)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found for season " + season));
    }

    @Override
    @Transactional
    public Transaction recordIncome(Season season, IncomeCategory category, BigDecimal amount,
                                    LocalDate date, String description, User actor) {
        authorization.require(actor, UserRole.FINANCIAL);
        SeasonBudget budget = budget(season);
        IncomeTransaction transaction = new IncomeTransaction(
                budget, category, amount, date, description);
        return save(budget, transaction, actor, "Income " + amount);
    }

    @Override
    @Transactional
    public Transaction recordExpense(Season season, ExpenseCategory category, BigDecimal amount,
                                     LocalDate date, String description, User actor) {
        authorization.require(actor, UserRole.FINANCIAL);
        SeasonBudget budget = budget(season);
        ExpenseTransaction transaction = new ExpenseTransaction(
                budget, category, amount, date, description);
        return save(budget, transaction, actor, "Expense " + amount);
    }

    @Override
    @Transactional
    public Transaction recordPlayerExpense(Season season, UUID playerId, BigDecimal amount,
                                           LocalDate date, String description, User actor) {
        authorization.require(actor, UserRole.FINANCIAL);
        Player player = players.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found: " + playerId));
        SeasonBudget budget = budget(season);
        PlayerExpenseTransaction transaction = new PlayerExpenseTransaction(
                budget, player, amount, date, description);
        return save(budget, transaction, actor, "Player salary expense " + amount + " for " + playerId);
    }

    private Transaction save(SeasonBudget budget, Transaction transaction, User actor, String details) {
        validation.validate(transaction);
        budget.addTransaction(transaction);
        budgets.save(budget);
        audit.record(actor, AuditAction.TRANSACTION_RECORDED,
                transaction.getClass().getSimpleName(), transaction.getId(), details);
        return transaction;
    }

    @Override
    @Transactional
    public Transaction reverse(Season season, UUID transactionId, User actor) {
        authorization.require(actor, UserRole.FINANCIAL);
        SeasonBudget budget = budget(season);
        budget.reverseTransaction(transactionId);
        budgets.save(budget);
        Transaction transaction = budget.getTransactions().stream()
                .filter(item -> item.getId().equals(transactionId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + transactionId));
        audit.record(actor, AuditAction.TRANSACTION_REVERSED,
                transaction.getClass().getSimpleName(), transactionId, "Transaction reversed");
        return transaction;
    }
}
