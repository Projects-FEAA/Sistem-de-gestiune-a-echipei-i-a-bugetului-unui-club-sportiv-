package org.sportsclub.dam.sports_club_manager.services.computation;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.domain.budget.*;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ComputationServiceTest {
    @Test
    void contractCostUsesAnnualSalaryAndTransferFee() {
        Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Forward", 9);
        Contract contract = new Contract(player, ContractType.PERMANENT,
                null, new BigDecimal("1200"), new BigDecimal("5000"),
                LocalDate.of(2026, 7, 1), null);
        ContractCostComputationServiceImpl service = new ContractCostComputationServiceImpl();
        assertEquals(0, service.annualSalary(contract).compareTo(new BigDecimal("14400")));
        assertEquals(0, service.activationCost(contract).compareTo(new BigDecimal("19400")));
    }

    @Test
    void budgetReportSeparatesIncomeAndExpenseCategoriesAndIgnoresReversedTransactions() {
        SeasonBudget budget = new SeasonBudget(new Season(2026, 2027), new BigDecimal("1000"));
        budget.addTransaction(new IncomeTransaction(budget, IncomeCategory.OTHER,
                new BigDecimal("250"), LocalDate.now(), "Sponsor"));
        budget.addTransaction(new IncomeTransaction(budget, IncomeCategory.TICKETS,
                new BigDecimal("50"), LocalDate.now(), "Tickets"));
        budget.addTransaction(new ExpenseTransaction(budget, ExpenseCategory.TRAVEL,
                new BigDecimal("100"), LocalDate.now(), "Travel"));

        ExpenseTransaction reversedExpense = new ExpenseTransaction(budget, ExpenseCategory.EQUIPMENT,
                new BigDecimal("25"), LocalDate.now(), "Reversed purchase");
        budget.addTransaction(reversedExpense);
        budget.reverseTransaction(reversedExpense.getId());

        BudgetReportComputationServiceImpl reports = new BudgetReportComputationServiceImpl();
        BudgetReport report = reports.compute(budget);

        assertEquals(0, report.remaining().compareTo(new BigDecimal("1200")));
        assertEquals(0, report.incomeByCategory().get(IncomeCategory.OTHER).compareTo(new BigDecimal("250")));
        assertEquals(0, report.incomeByCategory().get(IncomeCategory.TICKETS).compareTo(new BigDecimal("50")));
        assertEquals(0, report.expensesByCategory().get(ExpenseCategory.TRAVEL).compareTo(new BigDecimal("100")));
        assertEquals(0, report.expensesByCategory().get(ExpenseCategory.EQUIPMENT).compareTo(BigDecimal.ZERO));
        assertThrows(UnsupportedOperationException.class,
                () -> report.incomeByCategory().put(IncomeCategory.OTHER, BigDecimal.ZERO));
    }

    @Test
    void playerExpenseIsAlsoAnExpenseAndRetainsPlayerAssociation() {
        Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Forward", 9);
        SeasonBudget budget = new SeasonBudget(new Season(2026, 2027), new BigDecimal("2000"));
        PlayerExpenseTransaction salary = new PlayerExpenseTransaction(
                budget, player, new BigDecimal("500"), LocalDate.now(), "Monthly salary");
        budget.addTransaction(salary);

        assertEquals(player.getId(), salary.getPlayer().getId());
        assertEquals(0, budget.getSpent().compareTo(new BigDecimal("500")));
        assertEquals("SALARIES", salary.getCategory().name());
    }
}
