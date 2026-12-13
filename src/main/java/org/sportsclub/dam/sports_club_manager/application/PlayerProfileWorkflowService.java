package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerProfileView;
import org.sportsclub.dam.sports_club_manager.domain.user.User;

public interface PlayerProfileWorkflowService {
    PlayerProfileView ownProfile(User actor);
}
