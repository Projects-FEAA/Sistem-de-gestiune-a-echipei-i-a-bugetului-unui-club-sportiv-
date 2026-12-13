package org.sportsclub.dam.sports_club_manager.services.validation;

import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Injury;
import org.springframework.stereotype.Service;

@Service
public class InjuryValidationService implements DomainValidator<Injury> {
    @Override
    public void validate(Injury injury) {
        if (injury == null || !injury.hasValidDates()) {
            throw new BusinessRuleViolationException(
                    "Injury dates and player association are invalid.");
        }
    }
}
