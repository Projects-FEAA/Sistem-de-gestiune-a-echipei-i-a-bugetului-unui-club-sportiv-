package org.sportsclub.dam.sports_club_manager.application.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(OrderAnnotation.class)
class RESTApiIntegrationTest {
    private static final String BASE_URL = "http://localhost:8088/sportsclub";
    private static final String PLAYER_RESOURCE = BASE_URL + "/rest/data/players";
    private static final String USER_RESOURCE = BASE_URL + "/rest/data/users";
    private static final String PLAYER_WORKFLOW = BASE_URL + "/rest/appservice/players/register";

    @Autowired private IUserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;

    private final RestTemplate restTemplate = new RestTemplate();

    @Test
    @Order(1)
    void restResourceAndWorkflowEndpointsRequireBasicAuthAndPersistTheirResults() throws Exception {
        // The resource endpoints must reject requests without HTTP Basic credentials.
        assertThrows(HttpClientErrorException.Unauthorized.class,
                () -> restTemplate.getForEntity(PLAYER_RESOURCE, String.class));

        // Create a unique persisted account for this run; no shared fixture or cleanup is used.
        String username = TestDataSupport.uniqueUsername("rest-manager");
        String rawPassword = "RestTest-" + UUID.randomUUID();
        String passwordHash = passwordEncoder.encode(rawPassword);
        User manager = userRepository.save(
                new User(username, passwordHash, UserRole.MANAGER, null));

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, rawPassword);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));

        // 1. Create a player through the repository-backed REST resource.
        String originalName = TestDataSupport.uniqueName("RESTPlayer");
        int jerseyNumber = TestDataSupport.uniqueJersey();
        String createJson = "{\"name\":\"" + originalName
                + "\",\"birthDate\":\"2001-01-02\",\"position\":\"Defender\","
                + "\"jerseyNumber\":" + jerseyNumber + "}";

        ResponseEntity<String> created = restTemplate.exchange(
                PLAYER_RESOURCE, HttpMethod.POST, new HttpEntity<>(createJson, headers), String.class);
        assertEquals(200, created.getStatusCode().value());
        JsonNode createdPlayer = objectMapper.readTree(created.getBody());
        UUID playerId = UUID.fromString(createdPlayer.path("id").asText());

        // 2. Read the created player by id.
        ResponseEntity<String> fetched = restTemplate.exchange(
                PLAYER_RESOURCE + "/" + playerId, HttpMethod.GET,
                new HttpEntity<>(headers), String.class);
        assertEquals(200, fetched.getStatusCode().value());
        assertEquals(originalName, objectMapper.readTree(fetched.getBody()).path("name").asText());

        // 3. Update the same resource.
        String updatedName = originalName + "-updated";
        String updateJson = "{\"name\":\"" + updatedName
                + "\",\"birthDate\":\"2001-01-02\",\"position\":\"Midfielder\","
                + "\"jerseyNumber\":" + jerseyNumber + "}";
        ResponseEntity<String> updated = restTemplate.exchange(
                PLAYER_RESOURCE + "/" + playerId, HttpMethod.PUT,
                new HttpEntity<>(updateJson, headers), String.class);
        assertEquals(200, updated.getStatusCode().value());
        assertEquals(updatedName, objectMapper.readTree(updated.getBody()).path("name").asText());

        // 4. Verify the collection reflects the update.
        ResponseEntity<String> collection = restTemplate.exchange(
                PLAYER_RESOURCE, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        assertEquals(200, collection.getStatusCode().value());
        assertTrue(collection.getBody().contains(updatedName));

        // 5. Exercise a REST-RPC workflow; the actor is resolved from the authenticated principal.
        String workflowName = TestDataSupport.uniqueName("WorkflowPlayer");
        String workflowJson = "{\"name\":\"" + workflowName
                + "\",\"birthDate\":\"2000-02-03\",\"position\":\"Forward\","
                + "\"jerseyNumber\":" + TestDataSupport.uniqueJersey() + "}";
        ResponseEntity<String> workflowResult = restTemplate.exchange(
                PLAYER_WORKFLOW, HttpMethod.POST,
                new HttpEntity<>(workflowJson, headers), String.class);
        assertEquals(200, workflowResult.getStatusCode().value());
        assertEquals(workflowName,
                objectMapper.readTree(workflowResult.getBody()).path("name").asText());

        // User resources expose UserView only, never the stored password hash.
        ResponseEntity<String> users = restTemplate.exchange(
                USER_RESOURCE, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        assertEquals(200, users.getStatusCode().value());
        assertFalse(users.getBody().contains("passwordHash"));
        assertFalse(users.getBody().contains(passwordHash));
        assertFalse(users.getBody().contains(rawPassword));

        assertTrue(userRepository.findById(manager.getId()).isPresent());
        assertTrue(LocalDate.of(2001, 1, 2).isBefore(LocalDate.now()));
    }
}
