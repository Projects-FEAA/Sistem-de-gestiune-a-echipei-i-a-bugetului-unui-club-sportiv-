package org.sportsclub.dam.sports_club_manager.services.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.Injury;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DomainValidationServiceImpl implements IDomainValidationService {
    private final Validator validator;
    private final DomainValidator<Contract> contractValidation;
    private final DomainValidator<Injury> injuryValidation;
    private final DomainValidator<User> userValidation;

    @Autowired
    public DomainValidationServiceImpl(
            Validator validator,
            DomainValidator<Contract> contractValidation,
            DomainValidator<Injury> injuryValidation,
            DomainValidator<User> userValidation) {
        this.validator = validator;
        this.contractValidation = contractValidation;
        this.injuryValidation = injuryValidation;
        this.userValidation = userValidation;
    }

    public DomainValidationServiceImpl(Validator validator) {
        this(validator, new ContractValidationService(),
                new InjuryValidationService(), new UserValidationService());
    }

    @Override
    public void validate(Object target) {
        if (target == null) {
            throw new BusinessRuleViolationException("Validated object cannot be null.");
        }

        Set<ConstraintViolation<Object>> violations = validator.validate(target);
        if (!violations.isEmpty()) {
            String details = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new BusinessRuleViolationException("Validation failed: " + details);
        }

        if (target instanceof Contract contract) {
            contractValidation.validate(contract);
        } else if (target instanceof Injury injury) {
            injuryValidation.validate(injury);
        } else if (target instanceof User user) {
            userValidation.validate(user);
        }
    }
}
