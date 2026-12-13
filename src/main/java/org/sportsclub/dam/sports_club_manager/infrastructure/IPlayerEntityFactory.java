package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.player.Player;

import java.time.LocalDate;

public interface IPlayerEntityFactory {
    Player create(String name, LocalDate birthDate, String position, Integer jerseyNumber);
}
