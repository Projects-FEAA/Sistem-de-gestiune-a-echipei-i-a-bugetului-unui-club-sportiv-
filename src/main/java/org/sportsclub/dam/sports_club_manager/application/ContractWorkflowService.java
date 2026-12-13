package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.sportsclub.dam.sports_club_manager.domain.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ContractWorkflowService {
    Contract propose(UUID playerId, ContractType type, String originClub, BigDecimal monthlySalary,
                     BigDecimal transferFee, LocalDate start, LocalDate end, User actor);
    Contract activate(UUID playerId, UUID contractId, Season season, User actor);
    Contract expire(UUID playerId, UUID contractId, User actor);
    Contract terminate(UUID playerId, UUID contractId, User actor);
    List<Contract> findContracts(UUID playerId, User actor);
}
