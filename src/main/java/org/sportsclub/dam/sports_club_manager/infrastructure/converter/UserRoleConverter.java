package org.sportsclub.dam.sports_club_manager.infrastructure.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;

/**
 * Persists UserRole as its stable enum name while keeping the domain model
 * independent from its database representation.
 */
@Converter
public class UserRoleConverter implements AttributeConverter<UserRole, String> {
    @Override
    public String convertToDatabaseColumn(UserRole role) {
        return role == null ? null : role.name();
    }

    @Override
    public UserRole convertToEntityAttribute(String storedValue) {
        return storedValue == null ? null : UserRole.valueOf(storedValue);
    }
}
