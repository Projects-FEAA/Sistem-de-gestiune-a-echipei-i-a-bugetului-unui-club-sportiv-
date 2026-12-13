package org.sportsclub.dam.sports_club_manager.domain;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.domain.exception.InvalidStateTransitionException;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ContractTest {
    @Test
    void loanRequiresOriginClubAndEndDate() {
        Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Forward", 9);
        Contract invalid = new Contract(player, ContractType.LOAN, null,
                new BigDecimal("100"), BigDecimal.ZERO, LocalDate.of(2026, 1, 1), null);
        assertFalse(invalid.hasValidTerms());
        Contract valid = new Contract(player, ContractType.LOAN, "Origin FC",
                new BigDecimal("100"), BigDecimal.ZERO, LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1));
        assertTrue(valid.hasValidTerms());
    }

    @Test
    void expiredContractCannotBeReactivated() {
        Player player = new Player("Alex", LocalDate.of(2000, 1, 1), "Forward", 9);
        Contract contract = new Contract(player, ContractType.PERMANENT, null,
                new BigDecimal("100"), BigDecimal.ZERO, LocalDate.of(2026, 1, 1), null);
        contract.activate();
        contract.expire();
        assertThrows(InvalidStateTransitionException.class, contract::activate);
    }
}
