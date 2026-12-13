package org.sportsclub.dam.sports_club_manager.services.computation;

import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ContractCostComputationServiceImpl implements IContractCostComputationService {
    @Override
    public BigDecimal annualSalary(Contract contract) {
        return contract.getMonthlySalary().multiply(BigDecimal.valueOf(12));
    }

    @Override
    public BigDecimal activationCost(Contract contract) {
        return annualSalary(contract).add(contract.getTransferFee());
    }
}
