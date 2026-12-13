package org.sportsclub.dam.sports_club_manager.services.computation;

import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;

public interface IBudgetReportComputationService {
    BudgetReport compute(SeasonBudget budget);
}
