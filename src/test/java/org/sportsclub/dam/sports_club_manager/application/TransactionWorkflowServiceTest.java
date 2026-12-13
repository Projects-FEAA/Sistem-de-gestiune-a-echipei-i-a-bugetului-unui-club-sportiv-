package org.sportsclub.dam.sports_club_manager.application;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.budget.*;
import org.sportsclub.dam.sports_club_manager.domain.exception.InsufficientBudgetException;
import org.sportsclub.dam.sports_club_manager.domain.exception.UnauthorizedOperationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IAuditRecordRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.sportsclub.dam.sports_club_manager.services.validation.RoleAuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransactionWorkflowServiceTest {
    @Autowired private BudgetWorkflowService budgetWorkflow;
    @Autowired private TransactionWorkflowService transactionWorkflow;
    @Autowired private ISeasonBudgetRepository budgetRepository;
    @Autowired private IPlayerRepository playerRepository;
    @Autowired private IAuditRecordRepository auditRepository;
    @Autowired private RoleAuthorizationService authorization;

    @Test
    void financialWorkflowRecordsIncomeExpensesAndPlayerSalary() {
        User financial = new User(TestDataSupport.uniqueUsername("fin"), "hash", UserRole.FINANCIAL, null);
        Season season = TestDataSupport.uniqueSeason();
        SeasonBudget createdBudget = budgetWorkflow.create(season, new BigDecimal("500"), financial);

        Player player = playerRepository.save(new Player(
                TestDataSupport.uniqueName("SalaryPlayer"),
                LocalDate.of(2000, 1, 1), "Forward", TestDataSupport.uniqueJersey()));

        Transaction income = transactionWorkflow.recordIncome(season, IncomeCategory.OTHER,
                new BigDecimal("100"), LocalDate.now(), "Sponsor-" + season, financial);
        Transaction expense = transactionWorkflow.recordExpense(season, ExpenseCategory.TRAVEL,
                new BigDecimal("300"), LocalDate.now(), "Trip-" + season, financial);
        Transaction salary = transactionWorkflow.recordPlayerExpense(season, player.getId(),
                new BigDecimal("200"), LocalDate.now(), "Salary-" + season, financial);

        SeasonBudget savedBudget = budgetRepository.findBySeason(season).orElseThrow();
        assertInstanceOf(PlayerExpenseTransaction.class, salary);
        assertEquals(player.getId(), ((PlayerExpenseTransaction) salary).getPlayer().getId());
        assertEquals(0, savedBudget.getRemaining().compareTo(new BigDecimal("100")));

        var audits = auditRepository.findAll();
        assertTrue(audits.stream().anyMatch(r -> createdBudget.getId().equals(r.getEntityId())));
        assertTrue(audits.stream().anyMatch(r -> income.getId().equals(r.getEntityId())));
        assertTrue(audits.stream().anyMatch(r -> expense.getId().equals(r.getEntityId())));
        assertTrue(audits.stream().anyMatch(r -> salary.getId().equals(r.getEntityId())));

        assertThrows(InsufficientBudgetException.class, () -> transactionWorkflow.recordExpense(
                season, ExpenseCategory.EQUIPMENT, new BigDecimal("101"),
                LocalDate.now(), "Over budget", financial));
    }

    @Test
    void coachCannotCreateBudget() {
        User coach = new User(TestDataSupport.uniqueUsername("coach"), "hash", UserRole.COACH, null);
        assertThrows(UnauthorizedOperationException.class,
                () -> authorization.require(coach, UserRole.FINANCIAL));
    }
}
