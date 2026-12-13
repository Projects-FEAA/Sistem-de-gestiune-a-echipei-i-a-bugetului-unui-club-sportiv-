package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.IncomeCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.Transaction;
import org.sportsclub.dam.sports_club_manager.domain.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface TransactionWorkflowService {
    Transaction recordIncome(Season season, IncomeCategory category, BigDecimal amount,
                             LocalDate date, String description, User actor);

    Transaction recordExpense(Season season, ExpenseCategory category, BigDecimal amount,
                              LocalDate date, String description, User actor);

    Transaction recordPlayerExpense(Season season, UUID playerId, BigDecimal amount,
                                    LocalDate date, String description, User actor);

    Transaction reverse(Season season, UUID transactionId, User actor);
}
