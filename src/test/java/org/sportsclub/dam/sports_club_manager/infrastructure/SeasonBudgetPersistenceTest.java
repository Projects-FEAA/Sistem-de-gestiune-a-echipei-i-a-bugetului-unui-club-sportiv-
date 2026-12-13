package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.budget.*;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SeasonBudgetPersistenceTest {
    @Autowired private ISeasonBudgetRepository budgetRepository;
    @Autowired private IPlayerRepository playerRepository;

    @Test
    void seasonBudgetPersistsTransactionHierarchyUpdatesAndAuditTimestamps() throws InterruptedException {
        Player player = playerRepository.save(new Player(
                TestDataSupport.uniqueName("SalaryPlayer"),
                LocalDate.of(2000, 2, 2), "Forward", TestDataSupport.uniqueJersey()));

        Season season = TestDataSupport.uniqueSeason();
        SeasonBudget budget = new SeasonBudget(season, new BigDecimal("5000"));
        budget.addTransaction(new IncomeTransaction(budget, IncomeCategory.SPONSORSHIPS,
                new BigDecimal("1000"), LocalDate.now(), "Sponsor-" + season));
        ExpenseTransaction travel = new ExpenseTransaction(budget, ExpenseCategory.TRAVEL,
                new BigDecimal("250"), LocalDate.now(), "Travel-" + season);
        budget.addTransaction(travel);
        PlayerExpenseTransaction salary = new PlayerExpenseTransaction(budget, player,
                new BigDecimal("1200"), LocalDate.now(), "Salary-" + season);
        budget.addTransaction(salary);

        budgetRepository.save(budget);
        SeasonBudget loaded = budgetRepository.findById(budget.getId()).orElseThrow();

        assertEquals(0, loaded.getIncome().compareTo(new BigDecimal("1000")));
        assertEquals(0, loaded.getSpent().compareTo(new BigDecimal("1450")));
        assertEquals(0, loaded.getRemaining().compareTo(new BigDecimal("4550")));
        assertEquals(3, loaded.getTransactions().size());
        assertTrue(loaded.getTransactions().stream().anyMatch(
                tx -> tx instanceof PlayerExpenseTransaction pe
                        && pe.getPlayer().getId().equals(player.getId())));
        Instant createdAt = loaded.getCreatedAt();
        assertNotNull(createdAt);
        assertNotNull(loaded.getUpdatedAt());

        Thread.sleep(15);
        loaded.updateTotalAmount(new BigDecimal("6000"));
        loaded.reverseTransaction(travel.getId());
        budgetRepository.save(loaded);

        SeasonBudget updated = budgetRepository.findById(budget.getId()).orElseThrow();
        assertEquals(0, updated.getTotalAmount().compareTo(new BigDecimal("6000")));
        assertEquals(0, updated.getRemaining().compareTo(new BigDecimal("5800")));
        assertTrue(updated.getUpdatedAt().compareTo(createdAt) >= 0);
    }
}
