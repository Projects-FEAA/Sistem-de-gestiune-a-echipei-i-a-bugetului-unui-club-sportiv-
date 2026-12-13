package org.sportsclub.dam.sports_club_manager.services.computation;

import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.IncomeCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.IncomeTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.budget.Transaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.TransactionStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

@Service
public class BudgetReportComputationServiceImpl implements IBudgetReportComputationService {
    @Override
    public BudgetReport compute(SeasonBudget budget) {
        Map<IncomeCategory, BigDecimal> incomeByCategory = emptyIncomeTotals();
        Map<ExpenseCategory, BigDecimal> expensesByCategory = emptyExpenseTotals();

        for (Transaction transaction : budget.getTransactions()) {
            if (transaction.getStatus() != TransactionStatus.ACTIVE) {
                continue;
            }
            if (transaction instanceof IncomeTransaction income) {
                incomeByCategory.merge(income.getCategory(), income.getAmount(), BigDecimal::add);
            } else if (transaction instanceof ExpenseTransaction expense) {
                expensesByCategory.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
            }
        }

        return new BudgetReport(
                budget.getSeason(),
                budget.getTotalAmount(),
                budget.getIncome(),
                budget.getSpent(),
                budget.getRemaining(),
                Collections.unmodifiableMap(incomeByCategory),
                Collections.unmodifiableMap(expensesByCategory));
    }

    private Map<IncomeCategory, BigDecimal> emptyIncomeTotals() {
        Map<IncomeCategory, BigDecimal> totals = new EnumMap<>(IncomeCategory.class);
        for (IncomeCategory category : IncomeCategory.values()) {
            totals.put(category, BigDecimal.ZERO);
        }
        return totals;
    }

    private Map<ExpenseCategory, BigDecimal> emptyExpenseTotals() {
        Map<ExpenseCategory, BigDecimal> totals = new EnumMap<>(ExpenseCategory.class);
        for (ExpenseCategory category : ExpenseCategory.values()) {
            totals.put(category, BigDecimal.ZERO);
        }
        return totals;
    }
}
