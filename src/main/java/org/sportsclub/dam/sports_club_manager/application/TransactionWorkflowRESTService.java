package org.sportsclub.dam.sports_club_manager.application;

import jakarta.validation.Valid;
import org.sportsclub.dam.sports_club_manager.application.dtos.ExpenseTransactionRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.IncomeTransactionRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerExpenseTransactionRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.ReverseTransactionRequest;
import org.sportsclub.dam.sports_club_manager.domain.budget.Transaction;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;

@RequestMapping("/rest/appservice/transactions")
public interface TransactionWorkflowRESTService {
    @PostMapping(value = "/income", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Transaction recordIncome(@Valid @RequestBody IncomeTransactionRequest request, Principal principal);

    @PostMapping(value = "/expense", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Transaction recordExpense(@Valid @RequestBody ExpenseTransactionRequest request, Principal principal);

    @PostMapping(value = "/player-expense", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Transaction recordPlayerExpense(@Valid @RequestBody PlayerExpenseTransactionRequest request, Principal principal);

    @PostMapping(value = "/reverse", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Transaction reverse(@Valid @RequestBody ReverseTransactionRequest request, Principal principal);
}
