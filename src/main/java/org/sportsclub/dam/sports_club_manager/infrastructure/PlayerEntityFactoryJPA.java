package org.sportsclub.dam.sports_club_manager.infrastructure;

import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class PlayerEntityFactoryJPA implements IPlayerEntityFactory {
    @Override
    public Player create(String name, LocalDate birthDate, String position, Integer jerseyNumber) {
        return new Player(name, birthDate, position, jerseyNumber);
    }
}
