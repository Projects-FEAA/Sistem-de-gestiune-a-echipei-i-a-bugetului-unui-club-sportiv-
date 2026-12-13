package org.sportsclub.dam.sports_club_manager.domain.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.sportsclub.dam.sports_club_manager.domain.AuditedEntity;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;

import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username_normalized", columnNames = "username_normalized")
})
public class User extends AuditedEntity {
    @Id
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String username;

    @Column(name = "username_normalized", nullable = false, length = 100)
    private String usernameKey;

    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private UserRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    protected User() { }

    public User(String username, String passwordHash, UserRole role, Player player) {
        this.id = UUID.randomUUID();
        this.username = username == null ? null : username.trim();
        this.usernameKey = this.username == null ? null : this.username.toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
        this.role = role;
        this.player = player;
    }

    public boolean hasValidAssociation() {
        return role != null && ((role == UserRole.PLAYER && player != null) ||
                (role != UserRole.PLAYER && player == null));
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getUsernameKey() { return usernameKey; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
    public Player getPlayer() { return player; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role=" + role + "}";
    }
}
