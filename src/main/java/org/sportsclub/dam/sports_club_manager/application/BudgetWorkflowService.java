package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.user.User;

import java.math.BigDecimal;

public interface BudgetWorkflowService {
    SeasonBudget create(Season season, BigDecimal totalAmount, User actor);
}
