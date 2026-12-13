package org.sportsclub.dam.sports_club_manager.services.validation;

import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Injury;
import org.springframework.stereotype.Service;

@Service
public class InjuryValidationService implements DomainValidator<Injury> {
    @Override
    public void validate(Injury injury) {
        if (injury == null) {
            throw new BusinessRuleViolationException("Injury cannot be null.");
        }
        if (injury.getStartDate() != null && injury.getExpectedReturn() != null
                && !injury.getExpectedReturn().isAfter(injury.getStartDate())) {
            throw new BusinessRuleViolationException(
                    "Injury expected return date must be after the start date.");
        }
    }
}
