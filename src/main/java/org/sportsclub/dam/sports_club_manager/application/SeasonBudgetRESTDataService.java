package org.sportsclub.dam.sports_club_manager.application;

import jakarta.validation.Valid;
import org.sportsclub.dam.sports_club_manager.domain.budget.SeasonBudget;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/rest/data/budgets")
public interface SeasonBudgetRESTDataService {
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    List<SeasonBudget> list();

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    SeasonBudget getById(@PathVariable("id") UUID id);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    SeasonBudget create(@Valid @RequestBody SeasonBudget budget);

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    SeasonBudget update(@PathVariable("id") UUID id, @Valid @RequestBody SeasonBudget budget);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") UUID id);
}
