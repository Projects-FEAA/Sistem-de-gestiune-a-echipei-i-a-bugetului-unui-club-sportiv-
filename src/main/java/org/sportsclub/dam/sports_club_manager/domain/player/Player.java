package org.sportsclub.dam.sports_club_manager.domain.player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.sportsclub.dam.sports_club_manager.domain.AuditedEntity;
import org.sportsclub.dam.sports_club_manager.domain.exception.BusinessRuleViolationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "players", uniqueConstraints = {
        @UniqueConstraint(name = "uk_players_jersey_number", columnNames = "jersey_number")
})
@JsonRootName("player")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer", "handler", "availableForSelection"}, allowGetters = true)
public class Player extends AuditedEntity {
    @Id
    @JsonProperty
    private UUID id;

    @NotBlank
    @JsonProperty
    @Column(nullable = false, length = 120)
    private String name;

    @NotNull
    @JsonProperty
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @NotBlank
    @JsonProperty
    @Column(nullable = false, length = 80)
    private String position;

    @JsonProperty
    @Column(name = "jersey_number")
    private Integer jerseyNumber;

    @NotNull
    @JsonProperty
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private PlayerStatus status;

    @JsonProperty
    @Column(name = "manually_inactive", nullable = false)
    private boolean manuallyInactive;

    @Valid
    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    @JsonManagedReference("player-contracts")
    private List<Contract> contracts = new ArrayList<>();

    @Valid
    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    @JsonManagedReference("player-injuries")
    private List<Injury> injuries = new ArrayList<>();

    protected Player() { }

    public Player(String name, LocalDate birthDate, String position, Integer jerseyNumber) {
        this.id = UUID.randomUUID();
        this.name = name == null ? null : name.trim();
        this.birthDate = birthDate;
        this.position = position == null ? null : position.trim();
        this.jerseyNumber = jerseyNumber;
        this.manuallyInactive = false;
        this.status = PlayerStatus.ACTIVE;
        recalculateStatus();
    }

    public void updateDetails(String name, LocalDate birthDate, String position, Integer jerseyNumber) {
        this.name = name == null ? null : name.trim();
        this.birthDate = birthDate;
        this.position = position == null ? null : position.trim();
        this.jerseyNumber = jerseyNumber;
    }

    public void addContract(Contract contract) {
        if (contract == null || contract.getPlayer() == null || !id.equals(contract.getPlayer().getId()))
            throw new BusinessRuleViolationException("Contract must belong to this player.");
        if (contract.getStatus() == ContractStatus.ACTIVE && hasActiveContract())
            throw new BusinessRuleViolationException("A player may have only one active contract.");
        if (contracts.stream().anyMatch(existing -> existing.getId().equals(contract.getId()))) return;
        contract.setPlayer(this);
        contracts.add(contract);
    }

    public void removeContract(UUID contractId) {
        contracts.removeIf(c -> c.getId().equals(contractId));
    }

    public void addInjury(Injury injury) {
        if (injury == null || injury.getPlayer() == null || !id.equals(injury.getPlayer().getId()))
            throw new BusinessRuleViolationException("Injury must belong to this player.");
        if (injuries.stream().anyMatch(existing -> existing.getId().equals(injury.getId()))) return;
        injury.setPlayer(this);
        injuries.add(injury);
        recalculateStatus();
    }

    public void recoverInjury(UUID injuryId) {
        Injury injury = injuries.stream().filter(i -> i.getId().equals(injuryId)).findFirst()
                .orElseThrow(() -> new BusinessRuleViolationException("Injury not found for player."));
        injury.recover();
        recalculateStatus();
    }

    public boolean hasActiveInjuries() {
        return injuries.stream().anyMatch(i -> i.getStatus() == InjuryStatus.ACTIVE);
    }

    public boolean hasActiveContract() {
        return contracts.stream().anyMatch(c -> c.getStatus() == ContractStatus.ACTIVE);
    }

    public void deactivate() { manuallyInactive = true; recalculateStatus(); }
    public void activatePlayer() { manuallyInactive = false; recalculateStatus(); }

    public void recalculateStatus() {
        status = manuallyInactive ? PlayerStatus.INACTIVE :
                (hasActiveInjuries() ? PlayerStatus.UNAVAILABLE : PlayerStatus.ACTIVE);
    }

    public boolean isAvailableForSelection() { return status == PlayerStatus.ACTIVE; }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getPosition() { return position; }
    public Integer getJerseyNumber() { return jerseyNumber; }
    public PlayerStatus getStatus() { return status; }
    public boolean isManuallyInactive() { return manuallyInactive; }
    public List<Contract> getContracts() { return Collections.unmodifiableList(contracts); }
    public List<Injury> getInjuries() { return Collections.unmodifiableList(injuries); }
}
