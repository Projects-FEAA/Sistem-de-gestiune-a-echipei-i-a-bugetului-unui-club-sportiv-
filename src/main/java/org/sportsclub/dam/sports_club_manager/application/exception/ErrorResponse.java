package org.sportsclub.dam.sports_club_manager.application.exception;

public record ErrorResponse(int statusCode, String message) {
}
