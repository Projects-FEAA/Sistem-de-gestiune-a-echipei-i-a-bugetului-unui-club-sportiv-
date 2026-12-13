package org.sportsclub.dam.sports_club_manager.services.validation;

import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.springframework.stereotype.Service;

@Service
public class ContractValidationService implements DomainValidator<Contract> {
    @Override
    public void validate(Contract contract) {
        if (contract == null) {
            throw new BusinessRuleViolationException("Contract cannot be null.");
        }
        if (contract.getEndDate() != null && contract.getStartDate() != null
                && !contract.getEndDate().isAfter(contract.getStartDate())) {
            throw new BusinessRuleViolationException(
                    "Contract end date must be after start date.");
        }
        if (contract.getContractType() == ContractType.LOAN
                && (contract.getOriginClub() == null || contract.getOriginClub().isBlank()
                || contract.getEndDate() == null)) {
            throw new BusinessRuleViolationException(
                    "Loan contracts require an origin club and an end date.");
        }
    }
}
