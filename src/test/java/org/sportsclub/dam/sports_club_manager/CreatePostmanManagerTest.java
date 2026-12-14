package org.sportsclub.dam.sports_club_manager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserEntityFactory;

@SpringBootTest
class CreatePostmanManagerTest {

    @Autowired
    private IUserRepository users;

    @Autowired
    private IUserEntityFactory userFactory;

    @Test
    void createOrResetPostmanManager() {

        String username = "postman-manager";
        String password = "PostmanManager-2026!";

        User candidate = userFactory.create(
                username,
                password,
                UserRole.MANAGER,
                null);

        User user = users.findByUsername(username).orElse(candidate);

        if (user != candidate) {
            user.update(
                    username,
                    candidate.getPasswordHash(),
                    UserRole.MANAGER,
                    null);
        }

        users.save(user);

        System.out.println("Postman manager account created successfully.");
    }
}