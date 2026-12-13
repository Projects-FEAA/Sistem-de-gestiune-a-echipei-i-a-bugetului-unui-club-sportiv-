package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;

import java.math.BigDecimal;

public interface ISeasonBudgetEntityFactory {
    SeasonBudget create(Season season, BigDecimal totalAmount);
}
