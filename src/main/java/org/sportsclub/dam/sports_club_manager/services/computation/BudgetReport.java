package org.sportsclub.dam.sports_club_manager.services.computation;

import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.IncomeCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;

import java.math.BigDecimal;
import java.util.Map;

public record BudgetReport(
        Season season,
        BigDecimal initialBudget,
        BigDecimal income,
        BigDecimal spent,
        BigDecimal remaining,
        Map<IncomeCategory, BigDecimal> incomeByCategory,
        Map<ExpenseCategory, BigDecimal> expensesByCategory) {
}
