package org.sportsclub.dam.sports_club_manager.domain.player;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.sportsclub.dam.sports_club_manager.domain.AuditedEntity;
import org.sportsclub.dam.sports_club_manager.domain.exception.InvalidStateTransitionException;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "injuries", indexes = {
        @Index(name = "idx_injuries_player_status", columnList = "player_id,status")
})
public class Injury extends AuditedEntity {
    @Id
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String type;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "expected_return_date", nullable = false)
    private LocalDate expectedReturn;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private InjuryStatus status;

    protected Injury() { }

    public Injury(Player player, String type, LocalDate startDate, LocalDate expectedReturn) {
        this.id = UUID.randomUUID();
        this.player = player;
        this.type = type == null ? null : type.trim();
        this.startDate = startDate;
        this.expectedReturn = expectedReturn;
        this.status = InjuryStatus.ACTIVE;
    }

    public boolean hasValidDates() {
        return player != null && type != null && !type.isBlank() &&
                startDate != null && expectedReturn != null && expectedReturn.isAfter(startDate)
                && status != null;
    }

    public void recover() {
        if (status != InjuryStatus.ACTIVE)
            throw new InvalidStateTransitionException("Only an active injury can be recovered.");
        status = InjuryStatus.RECOVERED;
    }

    void setPlayer(Player player) { this.player = player; }
    public UUID getId() { return id; }
    public Player getPlayer() { return player; }
    public String getType() { return type; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpectedReturn() { return expectedReturn; }
    public InjuryStatus getStatus() { return status; }
}
