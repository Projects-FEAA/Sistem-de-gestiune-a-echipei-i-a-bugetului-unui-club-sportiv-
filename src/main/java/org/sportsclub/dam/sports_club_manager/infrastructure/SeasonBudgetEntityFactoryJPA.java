package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SeasonBudgetEntityFactoryJPA implements ISeasonBudgetEntityFactory {
    @Override
    public SeasonBudget create(Season season, BigDecimal totalAmount) {
        return new SeasonBudget(season, totalAmount);
    }
}
