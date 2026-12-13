package org.sportsclub.dam.sports_club_manager.services.validation;

import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.springframework.stereotype.Service;

@Service
public class UserValidationService implements DomainValidator<User> {
    @Override
    public void validate(User user) {
        if (user == null || !user.hasValidAssociation()) {
            throw new BusinessRuleViolationException(
                    "Only PLAYER users may have a player association.");
        }
    }
}
