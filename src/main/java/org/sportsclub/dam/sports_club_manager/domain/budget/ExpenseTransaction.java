package org.sportsclub.dam.sports_club_manager.domain.budget;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("EXPENSE")
public class ExpenseTransaction extends Transaction {
    @NotNull
    @JsonProperty
    @Enumerated(EnumType.STRING)
    @Column(name = "expense_category", length = 32)
    private ExpenseCategory category;

    protected ExpenseTransaction() { }

    public ExpenseTransaction(SeasonBudget budget, ExpenseCategory category,
                              BigDecimal amount, LocalDate date, String description) {
        super(budget, TransactionType.EXPENSE, amount, date, description);
        this.category = category;
    }

    @Override
    public ExpenseCategory getCategory() { return category; }
}
