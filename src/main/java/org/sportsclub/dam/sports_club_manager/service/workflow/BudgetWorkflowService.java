package org.sportsclub.dam.sports_club_manager.service.workflow;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.ISeasonBudgetRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
@Service public class BudgetWorkflowService implements BudgetWorkflow {
 private final ISeasonBudgetRepository store;
 private final ISeasonBudgetEntityFactory factory;
 private final org.sportsclub.dam.sports_club_manager.service.validation.RoleAuthorizationService authorization;
 private final org.sportsclub.dam.sports_club_manager.service.audit.AuditService audit;
 public BudgetWorkflowService(ISeasonBudgetRepository store, ISeasonBudgetEntityFactory factory, org.sportsclub.dam.sports_club_manager.service.validation.RoleAuthorizationService authorization, org.sportsclub.dam.sports_club_manager.service.audit.AuditService audit) { this.store=store; this.factory=factory; this.authorization=authorization; this.audit=audit; }
 public SeasonBudget create(Season season,BigDecimal totalAmount,User actor) {
  authorization.require(actor,UserRole.FINANCIAL);
  if(store.findBySeason(season).isPresent()) throw new org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException("A budget already exists for season "+season);
  SeasonBudget budget=factory.create(season,totalAmount); store.save(budget); audit.record(actor,org.sportsclub.dam.sports_club_manager.service.audit.AuditAction.BUDGET_CREATED,"SeasonBudget",budget.getId(),"Budget created for "+season); return budget;
 }
}
