package org.sportsclub.dam.sports_club_manager.domain.budget;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("INCOME")
public class IncomeTransaction extends Transaction {
    @NotNull
    @JsonProperty
    @Enumerated(EnumType.STRING)
    @Column(name = "income_category", length = 32)
    private IncomeCategory category;

    protected IncomeTransaction() { }

    public IncomeTransaction(SeasonBudget budget, IncomeCategory category,
                             BigDecimal amount, LocalDate date, String description) {
        super(budget, TransactionType.INCOME, amount, date, description);
        this.category = category;
    }

    @Override
    public IncomeCategory getCategory() { return category; }
}
