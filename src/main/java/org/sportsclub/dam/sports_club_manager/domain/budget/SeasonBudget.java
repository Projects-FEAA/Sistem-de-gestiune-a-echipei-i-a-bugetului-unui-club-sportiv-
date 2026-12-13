package org.sportsclub.dam.sports_club_manager.domain.budget;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.sportsclub.dam.sports_club_manager.domain.AuditedEntity;
import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;
import org.sportsclub.dam.sports_club_manager.domain.exception.InsufficientBudgetException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "season_budgets", uniqueConstraints = {
        @UniqueConstraint(name = "uk_budget_season", columnNames = {"season_start_year", "season_end_year"})
})
public class SeasonBudget extends AuditedEntity {
    @Id
    private UUID id;

    @NotNull
    @Embedded
    private Season season;

    @NotNull
    @Positive
    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Valid
    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<Transaction> transactions = new ArrayList<>();

    protected SeasonBudget() { }

    public SeasonBudget(Season season, BigDecimal totalAmount) {
        if (season == null) throw new IllegalArgumentException("Season is required.");
        if (totalAmount == null || totalAmount.signum() <= 0)
            throw new IllegalArgumentException("Budget total must be positive.");
        this.id = UUID.randomUUID();
        this.season = season;
        this.totalAmount = totalAmount;
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null || transaction.getBudget() == null || !id.equals(transaction.getBudget().getId()))
            throw new BusinessRuleViolationException("Transaction must belong to this season budget.");
        if (!transaction.hasValidFields())
            throw new BusinessRuleViolationException("Transaction fields are invalid.");
        if (transactions.stream().anyMatch(existing -> existing.getId().equals(transaction.getId()))) return;
        if (transaction.getType() == TransactionType.EXPENSE &&
                transaction.getStatus() == TransactionStatus.ACTIVE &&
                transaction.getAmount().compareTo(getRemaining()) > 0)
            throw new InsufficientBudgetException("Expense exceeds the remaining season budget.");
        transaction.setBudget(this);
        transactions.add(transaction);
    }

    public void reverseTransaction(UUID transactionId) {
        Transaction transaction = transactions.stream().filter(t -> t.getId().equals(transactionId)).findFirst()
                .orElseThrow(() -> new BusinessRuleViolationException("Transaction not found in this budget."));
        if (transaction.getType() == TransactionType.INCOME && getRemaining().subtract(transaction.getAmount()).signum() < 0)
            throw new InsufficientBudgetException("Cannot reverse income because existing expenses would exceed the remaining budget.");
        transaction.reverse();
    }

    public BigDecimal getIncome() { return sum(TransactionType.INCOME); }
    public BigDecimal getSpent() { return sum(TransactionType.EXPENSE); }
    public BigDecimal getRemaining() { return totalAmount.add(getIncome()).subtract(getSpent()); }

    private BigDecimal sum(TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getStatus() == TransactionStatus.ACTIVE && t.getType() == type)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() { return id; }
    public Season getSeason() { return season; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public List<Transaction> getTransactions() { return Collections.unmodifiableList(transactions); }
}
