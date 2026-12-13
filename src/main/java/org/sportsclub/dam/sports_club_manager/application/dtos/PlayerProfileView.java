package org.sportsclub.dam.sports_club_manager.application.dtos;

import org.sportsclub.dam.sports_club_manager.domain.player.Contract;
import org.sportsclub.dam.sports_club_manager.domain.player.PlayerStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PlayerProfileView(UUID playerId, String name, LocalDate birthDate, String position,
                                Integer jerseyNumber, PlayerStatus status,
                                boolean availableForSelection, List<Contract> contracts) { }
