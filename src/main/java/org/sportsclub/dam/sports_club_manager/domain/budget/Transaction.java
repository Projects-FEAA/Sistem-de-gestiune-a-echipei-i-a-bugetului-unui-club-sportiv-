package org.sportsclub.dam.sports_club_manager.domain.budget;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.Check;
import org.sportsclub.dam.sports_club_manager.domain.AuditedEntity;
import org.sportsclub.dam.sports_club_manager.domain.exception.InvalidStateTransitionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Common base class for all financial transactions. */
@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_transactions_budget", columnList = "season_budget_id"),
        @Index(name = "idx_transactions_status", columnList = "status")
})
@Check(constraints = "transaction_kind <> 'PLAYER_EXPENSE' OR player_id IS NOT NULL")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "transaction_kind", discriminatorType = DiscriminatorType.STRING)
public abstract class Transaction extends AuditedEntity {
    @Id
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "season_budget_id", nullable = false)
    private SeasonBudget budget;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TransactionType type;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Column(nullable = false)
    private LocalDate date;

    @Column(length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TransactionStatus status;

    protected Transaction() { }

    protected Transaction(SeasonBudget budget, TransactionType type, BigDecimal amount,
                          LocalDate date, String description) {
        this.id = UUID.randomUUID();
        this.budget = budget;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.description = description == null ? "" : description.trim();
        this.status = TransactionStatus.ACTIVE;
    }

    public abstract TransactionCategory getCategory();

    public boolean hasValidFields() {
        return id != null && budget != null && type != null && getCategory() != null
                && amount != null && amount.signum() > 0 && date != null && status != null;
    }

    public void reverse() {
        if (status != TransactionStatus.ACTIVE) {
            throw new InvalidStateTransitionException("Only an active transaction can be reversed.");
        }
        status = TransactionStatus.REVERSED;
    }

    void setBudget(SeasonBudget budget) { this.budget = budget; }
    public UUID getId() { return id; }
    public SeasonBudget getBudget() { return budget; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public TransactionStatus getStatus() { return status; }
}
