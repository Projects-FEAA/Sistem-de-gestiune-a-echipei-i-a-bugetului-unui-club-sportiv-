package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Transactional
public class SeasonBudgetRESTDataServiceImpl implements SeasonBudgetRESTDataService {
    @Autowired
    private ISeasonBudgetRepository budgetRepository;

    @Autowired
    private ISeasonBudgetEntityFactory budgetFactory;

    @Autowired
    private IDomainValidationService validation;

    @Override
    @PreAuthorize("hasAnyRole('MANAGER', 'FINANCIAL')")
    @Transactional(readOnly = true)
    public List<SeasonBudget> list() {
        return budgetRepository.findAll();
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER', 'FINANCIAL')")
    @Transactional(readOnly = true)
    public SeasonBudget getById(UUID id) {
        return budgetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Season budget not found: " + id));
    }

    @Override
    @PreAuthorize("hasRole('FINANCIAL')")
    public SeasonBudget create(SeasonBudget incoming) {
        if (incoming.getSeason() != null
                && budgetRepository.findBySeason(incoming.getSeason()).isPresent()) {
            throw new DuplicateEntityException("A budget already exists for season " + incoming.getSeason());
        }
        SeasonBudget budget = budgetFactory.create(incoming.getSeason(), incoming.getTotalAmount());
        validation.validate(budget);
        return budgetRepository.save(budget);
    }

    @Override
    @PreAuthorize("hasRole('FINANCIAL')")
    public SeasonBudget update(UUID id, SeasonBudget incoming) {
        SeasonBudget existing = getById(id);
        existing.updateTotalAmount(incoming.getTotalAmount());
        validation.validate(existing);
        return budgetRepository.save(existing);
    }

    @Override
    @PreAuthorize("hasRole('FINANCIAL')")
    public void delete(UUID id) {
        if (!budgetRepository.existsById(id)) {
            throw new EntityNotFoundException("Season budget not found: " + id);
        }
        budgetRepository.deleteById(id);
    }
}
