package org.sportsclub.dam.sports_club_manager.domain.player;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.sportsclub.dam.sports_club_manager.domain.AuditedEntity;
import org.sportsclub.dam.sports_club_manager.domain.exception.InvalidStateTransitionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "contracts", indexes = {
        @Index(name = "idx_contracts_player", columnList = "player_id")
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Contract extends AuditedEntity {
    @Id
    @JsonProperty
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    @JsonBackReference("player-contracts")
    private Player player;

    @NotNull
    @JsonProperty
    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false, length = 24)
    private ContractType contractType;

    @JsonProperty
    @Column(name = "origin_club", length = 150)
    private String originClub;

    @NotNull
    @Positive
    @JsonProperty
    @Column(name = "monthly_salary", nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlySalary;

    @NotNull
    @PositiveOrZero
    @JsonProperty
    @Column(name = "transfer_fee", nullable = false, precision = 14, scale = 2)
    private BigDecimal transferFee;

    @NotNull
    @JsonProperty
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @JsonProperty
    @Column(name = "end_date")
    private LocalDate endDate;

    @NotNull
    @JsonProperty
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ContractStatus status;

    protected Contract() { }

    public Contract(Player player, ContractType contractType, String originClub,
                    BigDecimal monthlySalary, BigDecimal transferFee,
                    LocalDate startDate, LocalDate endDate) {
        this.id = UUID.randomUUID();
        this.player = player;
        this.contractType = contractType;
        this.originClub = normalize(originClub);
        this.monthlySalary = monthlySalary;
        this.transferFee = transferFee;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = ContractStatus.PROPOSED;
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public boolean hasValidTerms() {
        if (player == null || contractType == null || monthlySalary == null ||
                monthlySalary.signum() <= 0 || transferFee == null || transferFee.signum() < 0 ||
                startDate == null || status == null) return false;
        if (endDate != null && !endDate.isAfter(startDate)) return false;
        return contractType != ContractType.LOAN || (originClub != null && endDate != null);
    }

    public void activate() {
        if (status != ContractStatus.PROPOSED)
            throw new InvalidStateTransitionException("Only a proposed contract can be activated.");
        status = ContractStatus.ACTIVE;
    }

    public void expire() {
        if (status != ContractStatus.ACTIVE)
            throw new InvalidStateTransitionException("Only an active contract can expire.");
        status = ContractStatus.EXPIRED;
    }

    public void terminate() {
        if (status != ContractStatus.PROPOSED && status != ContractStatus.ACTIVE)
            throw new InvalidStateTransitionException("Only proposed or active contracts can be terminated.");
        status = ContractStatus.TERMINATED;
    }

    void setPlayer(Player player) { this.player = player; }
    public UUID getId() { return id; }
    public Player getPlayer() { return player; }
    public ContractType getContractType() { return contractType; }
    public String getOriginClub() { return originClub; }
    public BigDecimal getMonthlySalary() { return monthlySalary; }
    public BigDecimal getTransferFee() { return transferFee; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public ContractStatus getStatus() { return status; }
}
