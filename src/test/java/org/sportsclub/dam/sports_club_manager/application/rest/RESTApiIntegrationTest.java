package org.sportsclub.dam.sports_club_manager.application.rest;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.sportsclub.dam.sports_club_manager.TestDataSupport;
import org.sportsclub.dam.sports_club_manager.domain.budget.Season;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.domain.user.User;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.infrastructure.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(OrderAnnotation.class)
class RESTApiIntegrationTest {
        private static final String BASE_URL = "http://localhost:8088/sportsclub";
        private static final String PLAYER_RESOURCE = BASE_URL + "/rest/data/players";
        private static final String BUDGET_RESOURCE = BASE_URL + "/rest/data/budgets";
        private static final String USER_RESOURCE = BASE_URL + "/rest/data/users";
        private static final String PLAYER_WORKFLOW = BASE_URL + "/rest/appservice/players";
        private static final String BUDGET_WORKFLOW = BASE_URL + "/rest/appservice/budgets";
        private static final String TRANSACTION_WORKFLOW = BASE_URL + "/rest/appservice/transactions";

        @Autowired
        private IUserRepository userRepository;
        @Autowired
        private IPlayerRepository playerRepository;
        @Autowired
        private PasswordEncoder passwordEncoder;
        @Autowired
        private JsonMapper objectMapper;

        private final RestTemplate restTemplate = new RestTemplate();

        @Test
        @Order(1)
        void playerResourcesAndWorkflowRequireAuthenticationAndPersistTheirResults() throws Exception {
                assertThrows(HttpClientErrorException.Unauthorized.class,
                                () -> restTemplate.getForEntity(PLAYER_RESOURCE, String.class));

                String username = TestDataSupport.uniqueUsername("rest-manager");
                String rawPassword = "RestTest-" + UUID.randomUUID();
                String passwordHash = passwordEncoder.encode(rawPassword);
                User manager = userRepository.save(
                                new User(username, passwordHash, UserRole.MANAGER, null));
                HttpHeaders headers = new SecurityHeadersFactory(username, rawPassword).generateHTTPHeaders();

                String originalName = TestDataSupport.uniqueName("RESTPlayer");
                int jerseyNumber = TestDataSupport.uniqueJersey();
                String createJson = "{\"name\":\"" + originalName
                                + "\",\"birthDate\":\"2001-01-02\",\"position\":\"Defender\","
                                + "\"jerseyNumber\":" + jerseyNumber + "}";

                ResponseEntity<String> created = restTemplate.exchange(
                                PLAYER_RESOURCE, HttpMethod.POST, new HttpEntity<>(createJson, headers), String.class);
                assertEquals(200, created.getStatusCode().value());
                JsonNode createdPlayer = objectMapper.readTree(created.getBody());
                UUID playerId = UUID.fromString(createdPlayer.path("id").asString());

                ResponseEntity<String> fetched = restTemplate.exchange(
                                PLAYER_RESOURCE + "/" + playerId, HttpMethod.GET,
                                new HttpEntity<>(headers), String.class);
                assertEquals(200, fetched.getStatusCode().value());
                assertEquals(originalName, objectMapper.readTree(fetched.getBody()).path("name").asText());

                String updatedName = originalName + "-updated";
                String updateJson = "{\"name\":\"" + updatedName
                                + "\",\"birthDate\":\"2001-01-02\",\"position\":\"Midfielder\","
                                + "\"jerseyNumber\":" + jerseyNumber + "}";
                ResponseEntity<String> updated = restTemplate.exchange(
                                PLAYER_RESOURCE + "/" + playerId, HttpMethod.PUT,
                                new HttpEntity<>(updateJson, headers), String.class);
                assertEquals(200, updated.getStatusCode().value());
                assertEquals(updatedName, objectMapper.readTree(updated.getBody()).path("name").asText());

                ResponseEntity<String> collection = restTemplate.exchange(
                                PLAYER_RESOURCE, HttpMethod.GET, new HttpEntity<>(headers), String.class);
                assertEquals(200, collection.getStatusCode().value());
                assertTrue(collection.getBody().contains(updatedName));

                String workflowName = TestDataSupport.uniqueName("WorkflowPlayer");
                String workflowJson = "{\"name\":\"" + workflowName
                                + "\",\"birthDate\":\"2000-02-03\",\"position\":\"Forward\","
                                + "\"jerseyNumber\":" + TestDataSupport.uniqueJersey() + "}";
                ResponseEntity<String> workflowResult = restTemplate.exchange(
                                PLAYER_WORKFLOW + "/register", HttpMethod.POST,
                                new HttpEntity<>(workflowJson, headers), String.class);
                assertEquals(200, workflowResult.getStatusCode().value());
                assertEquals(workflowName,
                                objectMapper.readTree(workflowResult.getBody()).path("name").asText());

                ResponseEntity<Void> deleted = restTemplate.exchange(
                                PLAYER_RESOURCE + "/" + playerId, HttpMethod.DELETE,
                                new HttpEntity<>(headers), Void.class);
                assertEquals(200, deleted.getStatusCode().value());
                assertThrows(HttpClientErrorException.NotFound.class,
                                () -> restTemplate.exchange(PLAYER_RESOURCE + "/" + playerId, HttpMethod.GET,
                                                new HttpEntity<>(headers), String.class));

                ResponseEntity<String> users = restTemplate.exchange(
                                USER_RESOURCE, HttpMethod.GET, new HttpEntity<>(headers), String.class);
                assertEquals(200, users.getStatusCode().value());
                assertFalse(users.getBody().contains("passwordHash"));
                assertFalse(users.getBody().contains(passwordHash));
                assertFalse(users.getBody().contains(rawPassword));
                assertTrue(userRepository.findById(manager.getId()).isPresent());
        }

        @Test
        @Order(2)
        void budgetResourceSupportsCrudAndRestrictsWritesToFinancialRole() throws Exception {
                HttpHeaders financialHeaders = authenticatedHeaders(UserRole.FINANCIAL);
                HttpHeaders coachHeaders = authenticatedHeaders(UserRole.COACH);
                Season season = TestDataSupport.uniqueSeason();

                String budgetJson = "{\"season\":{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear() + "},\"totalAmount\":5000}";
                assertThrows(HttpClientErrorException.Forbidden.class,
                                () -> restTemplate.exchange(BUDGET_RESOURCE, HttpMethod.POST,
                                                new HttpEntity<>(budgetJson, coachHeaders), String.class));

                ResponseEntity<String> created = restTemplate.exchange(
                                BUDGET_RESOURCE, HttpMethod.POST,
                                new HttpEntity<>(budgetJson, financialHeaders), String.class);
                assertEquals(200, created.getStatusCode().value());
                UUID budgetId = UUID.fromString(objectMapper.readTree(created.getBody()).path("id").asString());

                ResponseEntity<String> fetched = restTemplate.exchange(
                                BUDGET_RESOURCE + "/" + budgetId, HttpMethod.GET,
                                new HttpEntity<>(financialHeaders), String.class);
                assertEquals(200, fetched.getStatusCode().value());
                assertEquals(0, new BigDecimal(objectMapper.readTree(fetched.getBody())
                                .path("totalAmount").asText()).compareTo(new BigDecimal("5000")));

                String updateJson = "{\"season\":{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear() + "},\"totalAmount\":6000}";
                ResponseEntity<String> updated = restTemplate.exchange(
                                BUDGET_RESOURCE + "/" + budgetId, HttpMethod.PUT,
                                new HttpEntity<>(updateJson, financialHeaders), String.class);
                assertEquals(200, updated.getStatusCode().value());
                assertEquals(0, new BigDecimal(objectMapper.readTree(updated.getBody())
                                .path("totalAmount").asText()).compareTo(new BigDecimal("6000")));

                ResponseEntity<String> collection = restTemplate.exchange(
                                BUDGET_RESOURCE, HttpMethod.GET, new HttpEntity<>(financialHeaders), String.class);
                assertTrue(collection.getBody().contains(budgetId.toString()));

                restTemplate.exchange(BUDGET_RESOURCE + "/" + budgetId, HttpMethod.DELETE,
                                new HttpEntity<>(financialHeaders), Void.class);
                assertThrows(HttpClientErrorException.NotFound.class,
                                () -> restTemplate.exchange(BUDGET_RESOURCE + "/" + budgetId, HttpMethod.GET,
                                                new HttpEntity<>(financialHeaders), String.class));
        }

        @Test
        @Order(3)
        void userResourceIsManagerOnlyAndReturnsSanitizedDtos() throws Exception {
                HttpHeaders managerHeaders = authenticatedHeaders(UserRole.MANAGER);
                HttpHeaders coachHeaders = authenticatedHeaders(UserRole.COACH);

                assertThrows(HttpClientErrorException.Forbidden.class,
                                () -> restTemplate.exchange(USER_RESOURCE, HttpMethod.GET,
                                                new HttpEntity<>(coachHeaders), String.class));

                String username = TestDataSupport.uniqueUsername("created-user");
                String password = "UserTest-" + UUID.randomUUID();
                String createJson = "{\"username\":\"" + username + "\",\"password\":\""
                                + password + "\",\"role\":\"FINANCIAL\",\"playerId\":null}";
                ResponseEntity<String> created = restTemplate.exchange(
                                USER_RESOURCE, HttpMethod.POST,
                                new HttpEntity<>(createJson, managerHeaders), String.class);
                assertEquals(200, created.getStatusCode().value());
                JsonNode createdUser = objectMapper.readTree(created.getBody());
                UUID userId = UUID.fromString(createdUser.path("id").asString());
                assertFalse(createdUser.has("password"));
                assertFalse(createdUser.has("passwordHash"));

                String updatedUsername = username + "-updated";
                String updateJson = "{\"username\":\"" + updatedUsername
                                + "\",\"password\":null,\"role\":\"FINANCIAL\",\"playerId\":null}";
                ResponseEntity<String> updated = restTemplate.exchange(
                                USER_RESOURCE + "/" + userId, HttpMethod.PUT,
                                new HttpEntity<>(updateJson, managerHeaders), String.class);
                assertEquals(200, updated.getStatusCode().value());
                assertEquals(updatedUsername, objectMapper.readTree(updated.getBody()).path("username").asText());

                ResponseEntity<String> collection = restTemplate.exchange(
                                USER_RESOURCE, HttpMethod.GET, new HttpEntity<>(managerHeaders), String.class);
                assertTrue(collection.getBody().contains(updatedUsername));

                restTemplate.exchange(USER_RESOURCE + "/" + userId, HttpMethod.DELETE,
                                new HttpEntity<>(managerHeaders), Void.class);
                assertThrows(HttpClientErrorException.NotFound.class,
                                () -> restTemplate.exchange(USER_RESOURCE + "/" + userId, HttpMethod.GET,
                                                new HttpEntity<>(managerHeaders), String.class));
        }

        @Test
        @Order(4)
        void budgetAndTransactionWorkflowEndpointsPersistAndReturnReport() throws Exception {
                HttpHeaders financialHeaders = authenticatedHeaders(UserRole.FINANCIAL);
                Season season = TestDataSupport.uniqueSeason();
                Player player = playerRepository.save(new Player(
                                TestDataSupport.uniqueName("WorkflowSalaryPlayer"),
                                LocalDate.of(2000, 2, 2), "Forward", TestDataSupport.uniqueJersey()));

                String budgetJson = "{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear() + ",\"totalAmount\":5000}";
                ResponseEntity<String> createdBudget = restTemplate.exchange(
                                BUDGET_WORKFLOW + "/create", HttpMethod.POST,
                                new HttpEntity<>(budgetJson, financialHeaders), String.class);
                assertEquals(200, createdBudget.getStatusCode().value());

                String date = LocalDate.now().toString();
                String incomeJson = "{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear()
                                + ",\"category\":\"OTHER\",\"amount\":1000,\"date\":\"" + date
                                + "\",\"description\":\"REST sponsor\"}";
                ResponseEntity<String> income = restTemplate.exchange(
                                TRANSACTION_WORKFLOW + "/income", HttpMethod.POST,
                                new HttpEntity<>(incomeJson, financialHeaders), String.class);
                assertEquals(200, income.getStatusCode().value());

                String expenseJson = "{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear()
                                + ",\"category\":\"TRAVEL\",\"amount\":300,\"date\":\"" + date
                                + "\",\"description\":\"REST travel\"}";
                ResponseEntity<String> expense = restTemplate.exchange(
                                TRANSACTION_WORKFLOW + "/expense", HttpMethod.POST,
                                new HttpEntity<>(expenseJson, financialHeaders), String.class);
                assertEquals(200, expense.getStatusCode().value());
                UUID expenseId = UUID.fromString(objectMapper.readTree(expense.getBody()).path("id").asString());

                String playerExpenseJson = "{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear()
                                + ",\"playerId\":\"" + player.getId() + "\",\"amount\":500,\"date\":\""
                                + date + "\",\"description\":\"REST player salary\"}";
                ResponseEntity<String> playerExpense = restTemplate.exchange(
                                TRANSACTION_WORKFLOW + "/player-expense", HttpMethod.POST,
                                new HttpEntity<>(playerExpenseJson, financialHeaders), String.class);
                assertEquals(200, playerExpense.getStatusCode().value());
                JsonNode playerExpenseResult = objectMapper.readTree(playerExpense.getBody());
                assertEquals(player.getId().toString(), playerExpenseResult.path("playerId").asText());

                ResponseEntity<String> budgetCollection = restTemplate.exchange(
                                BUDGET_RESOURCE, HttpMethod.GET, new HttpEntity<>(financialHeaders), String.class);
                assertEquals(200, budgetCollection.getStatusCode().value());
                assertTrue(budgetCollection.getBody().contains(player.getId().toString()));
                assertFalse(budgetCollection.getBody().contains("hibernateLazyInitializer"));

                String reverseJson = "{\"startYear\":" + season.startYear()
                                + ",\"endYear\":" + season.endYear()
                                + ",\"transactionId\":\"" + expenseId + "\"}";
                ResponseEntity<String> reversed = restTemplate.exchange(
                                TRANSACTION_WORKFLOW + "/reverse", HttpMethod.POST,
                                new HttpEntity<>(reverseJson, financialHeaders), String.class);
                assertEquals(200, reversed.getStatusCode().value());
                assertEquals("REVERSED", objectMapper.readTree(reversed.getBody()).path("status").asText());

                ResponseEntity<String> report = restTemplate.exchange(
                                BUDGET_WORKFLOW + "/report?startYear=" + season.startYear()
                                                + "&endYear=" + season.endYear(),
                                HttpMethod.GET, new HttpEntity<>(financialHeaders), String.class);
                assertEquals(200, report.getStatusCode().value());
                JsonNode reportJson = objectMapper.readTree(report.getBody());
                assertEquals(0, new BigDecimal(reportJson.path("income").asText())
                                .compareTo(new BigDecimal("1000")));
                assertEquals(0, new BigDecimal(reportJson.path("spent").asText())
                                .compareTo(new BigDecimal("500")));
                assertEquals(0, new BigDecimal(reportJson.path("remaining").asText())
                                .compareTo(new BigDecimal("5500")));
        }

        private HttpHeaders authenticatedHeaders(UserRole role) {
                String username = TestDataSupport.uniqueUsername("rest-" + role.name().toLowerCase());
                String password = "RestTest-" + UUID.randomUUID();
                userRepository.save(new User(username, passwordEncoder.encode(password), role, null));
                return new SecurityHeadersFactory(username, password).generateHTTPHeaders();
        }
}
