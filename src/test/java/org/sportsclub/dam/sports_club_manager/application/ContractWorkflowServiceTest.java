package org.sportsclub.dam.sports_club_manager.application;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractStatus;
import org.sportsclub.dam.sports_club_manager.domain.player.ContractType;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IAuditRecordRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.services.audit.AuditAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ContractWorkflowServiceTest {
    @Autowired private ContractWorkflowService contractWorkflow;
    @Autowired private BudgetWorkflowService budgetWorkflow;
    @Autowired private IPlayerRepository playerRepository;
    @Autowired private IAuditRecordRepository auditRepository;

    @Test
    void managerCanProposeAndActivateContractWithinRemainingBudget() {
        Player player = playerRepository.save(new Player(
                TestDataSupport.uniqueName("ContractPlayer"),
                LocalDate.of(2000, 1, 1), "Forward", TestDataSupport.uniqueJersey()));
        Season season = TestDataSupport.uniqueSeason();
        User financial = new User(TestDataSupport.uniqueUsername("fin"), "hash", UserRole.FINANCIAL, null);
        SeasonBudget budget = budgetWorkflow.create(season, new BigDecimal("15000"), financial);

        User manager = new User(TestDataSupport.uniqueUsername("mgr"), "hash", UserRole.MANAGER, null);
        Contract contract = contractWorkflow.propose(
                player.getId(), ContractType.PERMANENT, null,
                new BigDecimal("1000"), new BigDecimal("3000"),
                LocalDate.of(2026, 7, 1), null, manager);

        Contract activated = contractWorkflow.activate(player.getId(), contract.getId(), season, manager);
        assertEquals(ContractStatus.ACTIVE, activated.getStatus());

        Player reloaded = playerRepository.findById(player.getId()).orElseThrow();
        assertEquals(ContractStatus.ACTIVE, reloaded.getContracts().getFirst().getStatus());

        var audits = auditRepository.findAll();
        assertTrue(audits.stream().anyMatch(
                r -> budget.getId().equals(r.getEntityId()) && r.getAction() == AuditAction.BUDGET_CREATED));
        assertTrue(audits.stream().anyMatch(
                r -> contract.getId().equals(r.getEntityId()) && r.getAction() == AuditAction.CONTRACT_PROPOSED));
        assertTrue(audits.stream().anyMatch(
                r -> contract.getId().equals(r.getEntityId()) && r.getAction() == AuditAction.CONTRACT_ACTIVATED));
    }
}
