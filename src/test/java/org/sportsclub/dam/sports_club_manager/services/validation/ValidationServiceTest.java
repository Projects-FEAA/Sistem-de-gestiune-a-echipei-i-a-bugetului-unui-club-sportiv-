package org.sportsclub.dam.sports_club_manager.services.validation;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseCategory;
import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.PlayerExpenseTransaction;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.sportsclub.dam.sports_club_manager.domain.player.Injury;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidationServiceTest {
    @Test
    void invalidLoanContractIsRejected() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            DomainValidationServiceImpl service = new DomainValidationServiceImpl(factory.getValidator());
            Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Forward", 9);
            Contract invalid = new Contract(player, ContractType.LOAN, null,
                    new BigDecimal("100"), BigDecimal.ZERO, LocalDate.of(2026, 1, 1), null);
            assertThrows(BusinessRuleViolationException.class, () -> service.validate(invalid));
        }
    }

    @Test
    void injuryExpectedReturnMustBeAfterStartDate() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            DomainValidationServiceImpl service = new DomainValidationServiceImpl(factory.getValidator());
            Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Defender", 4);
            LocalDate start = LocalDate.of(2026, 4, 10);
            Injury invalid = new Injury(player, "knee", start, start);
            assertThrows(BusinessRuleViolationException.class, () -> service.validate(invalid));
        }
    }

    @Test
    void userRoleMustMatchPlayerAssociation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            DomainValidationServiceImpl service = new DomainValidationServiceImpl(factory.getValidator());
            Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Midfielder", 8);
            User invalid = new User("coach", "bcrypt-hash", UserRole.COACH, player);
            assertThrows(BusinessRuleViolationException.class, () -> service.validate(invalid));
        }
    }

    @Test
    void transactionMustHavePositiveAmount() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            DomainValidationServiceImpl service = new DomainValidationServiceImpl(factory.getValidator());
            SeasonBudget budget = new SeasonBudget(new Season(2026, 2027), new BigDecimal("1000"));
            ExpenseTransaction invalid = new ExpenseTransaction(budget, ExpenseCategory.TRAVEL,
                    BigDecimal.ZERO, LocalDate.of(2026, 4, 10), "Invalid amount");
            assertThrows(BusinessRuleViolationException.class, () -> service.validate(invalid));
        }
    }

    @Test
    void playerExpenseMustReferenceAPlayer() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            DomainValidationServiceImpl service = new DomainValidationServiceImpl(factory.getValidator());
            SeasonBudget budget = new SeasonBudget(new Season(2026, 2027), new BigDecimal("1000"));
            PlayerExpenseTransaction invalid = new PlayerExpenseTransaction(
                    budget, null, new BigDecimal("100"), LocalDate.now(), "Salary");
            assertThrows(BusinessRuleViolationException.class, () -> service.validate(invalid));
        }
    }
}
