package org.sportsclub.dam.sports_club_manager.services.computation;

import org.sportsclub.dam.sports_club_manager.domain.player.Contract;

import java.math.BigDecimal;

public interface IContractCostComputationService {
    BigDecimal annualSalary(Contract contract);
    BigDecimal activationCost(Contract contract);
}
