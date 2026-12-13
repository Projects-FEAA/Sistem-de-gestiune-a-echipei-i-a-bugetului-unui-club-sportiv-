package org.sportsclub.dam.sports_club_manager.application.rest;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;

/** Creates HTTP headers for tests that exercise endpoints protected by HTTP Basic. */
final class SecurityHeadersFactory {
    private final String username;
    private final String password;

    SecurityHeadersFactory(String username, String password) {
        this.username = username;
        this.password = password;
    }

    HttpHeaders generateHTTPHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, password);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        return headers;
    }
}
