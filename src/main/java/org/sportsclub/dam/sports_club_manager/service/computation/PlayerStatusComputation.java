package org.sportsclub.dam.sports_club_manager.service.computation;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.player.PlayerStatus;
public interface PlayerStatusComputation { PlayerStatus compute(Player player); }
