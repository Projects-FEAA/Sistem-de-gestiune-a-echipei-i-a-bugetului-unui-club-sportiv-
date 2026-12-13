package org.sportsclub.dam.sports_club_manager.application;

import jakarta.validation.Valid;
import org.sportsclub.dam.sports_club_manager.application.dtos.BudgetCreateRequest;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.sportsclub.dam.sports_club_manager.services.computation.BudgetReport;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RequestMapping("/rest/appservice/budgets")
public interface BudgetWorkflowRESTService {
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    SeasonBudget create(@Valid @RequestBody BudgetCreateRequest request, Principal principal);

    @GetMapping(value = "/report", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    BudgetReport report(@RequestParam("startYear") int startYear,
                        @RequestParam("endYear") int endYear,
                        Principal principal);
}
