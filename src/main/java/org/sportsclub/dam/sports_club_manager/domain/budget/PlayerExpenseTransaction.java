package org.sportsclub.dam.sports_club_manager.domain.budget;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@DiscriminatorValue("PLAYER_EXPENSE")
public class PlayerExpenseTransaction extends ExpenseTransaction {
    @NotNull
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    protected PlayerExpenseTransaction() { }

    public PlayerExpenseTransaction(SeasonBudget budget, Player player,
                                    BigDecimal amount, LocalDate date, String description) {
        super(budget, ExpenseCategory.SALARIES, amount, date, description);
        this.player = player;
    }

    @Override
    public boolean hasValidFields() {
        return player != null && super.hasValidFields();
    }

    @JsonIgnore
    public Player getPlayer() { return player; }

    @JsonProperty("playerId")
    public UUID getPlayerId() { return player == null ? null : player.getId(); }
}
