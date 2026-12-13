package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.services.computation.BudgetReport;

public interface BudgetReportWorkflowService {
    BudgetReport report(Season season, User actor);
}
