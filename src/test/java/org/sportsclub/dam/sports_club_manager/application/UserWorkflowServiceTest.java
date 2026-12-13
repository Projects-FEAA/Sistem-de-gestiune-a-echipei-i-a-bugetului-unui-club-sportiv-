package org.sportsclub.dam.sports_club_manager.application;

import org.junit.jupiter.api.Test;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.application.dtos.UserView;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserWorkflowServiceTest {
    @Autowired private UserWorkflowService userWorkflow;
    @Autowired private IUserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void passwordsAreStoredAsBcryptAndWorkflowReturnsSanitizedView() {
        User manager = new User(TestDataSupport.uniqueUsername("mgr"), "not-used", UserRole.MANAGER, null);
        String username = TestDataSupport.uniqueUsername("finance");

        UserView view = userWorkflow.create(username, "secret123", UserRole.FINANCIAL, null, manager);
        User stored = userRepository.findByUsername(username.toUpperCase(Locale.ROOT)).orElseThrow();

        assertNotEquals("secret123", stored.getPasswordHash());
        assertTrue(passwordEncoder.matches("secret123", stored.getPasswordHash()));
        assertEquals(username, view.username());
        assertEquals(view.id(), userWorkflow.find(view.id(), manager).id());
    }
}
