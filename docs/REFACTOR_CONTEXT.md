# REFACTOR CONTEXT (read fully before doing anything)

Project: "Sports Club Manager" (team + budget management for a sports club). Spring Boot 4.1.x, Java 21, Maven wrapper (`./mvnw`), single module, base package `org.sportsclub.dam.sports_club_manager` (called BASE below). University project, Sprint 4 (REST) is the current deliverable. STOP at Sprint 4 requirements.

The professor's reference project (read-only, structural/style reference only, never copy business code, never commit it):
`git clone https://github.com/Fazekas197/repo_fin.git ../repo_fin_reference` -> module `msd.t3_c9.springboot_rest_data_services`. Skip the clone if `../repo_fin_reference` already exists.

Professor feedback: "Domain: JpaEntities", "Infrastructure: JpaRepositories", "Tests: service-jpa-tests", "TD: domain-persistent-entities", "TD: tests-PG". Meaning: domain classes ARE the JPA entities (no parallel model); repositories are Spring JpaRepositories in infrastructure; service tests run on the JPA repositories; tests run on PostgreSQL.

Database: local PostgreSQL, db `bazadate`, localhost:5432, user `postgres`, password ONLY from env var `DB_PASSWORD` (application.properties reads ${DB_URL}, ${DB_USERNAME}, ${DB_PASSWORD}). The working copy of `src/main/resources/application.properties` may contain uncommitted local edits with a real password as the fallback value. Before the first commit set the fallback to `postgres`. NEVER commit, print, log or copy a real password. The database is empty; Hibernate `ddl-auto=update` creates the tables.

## Current state (verified)
- `domain/model`: plain POJO aggregates Player(+Contract, Injury), SeasonBudget(+Transaction hierarchy: IncomeTransaction, ExpenseTransaction, PlayerExpenseTransaction), User, record Season. They use `reconstitute(...)`, final fields, and reference other entities only by UUID (e.g. Contract.playerId).
- `domain/enums`, `domain/exception`, `domain/factory` (PlayerFactory, SeasonBudgetFactory, UserFactory).
- `infrastructure/persistence/entity/*JpaEntity` + `AuditedJpaEntity` + `SeasonJpaValue`: a SECOND duplicated JPA model. `infrastructure/persistence/PersistenceMapper` converts between them. `infrastructure/{player,budget,user}`: `XStore` interface + `InMemoryXStore` + `JpaXStore`. `infrastructure/persistence/repository`: 6 Spring JpaRepository interfaces. `infrastructure/persistence/listener/PersistenceAuditListener`.
- `service/{audit,computation,validation,workflow}`: interfaces + `Default*`/`*Service` implementations; `InMemoryAuditService`; workflow services take `User actor` and use RoleAuthorizationService; PlayerView/UserView/PlayerProfileView records live in service/workflow.
- `config/DomainServicesConfiguration` only declares a BCrypt PasswordEncoder.
- Tests use InMemory stores or H2 (`application-test.properties`, profile `test`).
- Known duplicated logic: player status computed in both `Player.recalculateStatus()` and `PlayerStatusComputationService`; *ValidationService classes re-check fields already covered by Bean Validation annotations; two model layers; in-memory vs JPA stores; two audit mechanisms.

## Target structure (professor's style: domain / infrastructure / services / application)
```
BASE/
  SportsClubManagerApplication.java
  config/            PasswordEncoder bean, SecurityConfiguration
  domain/
    player/          Player, Contract, Injury (+ PlayerStatus, ContractType, ContractStatus, InjuryStatus)
    budget/          SeasonBudget, Season, Transaction (abstract), IncomeTransaction, ExpenseTransaction, PlayerExpenseTransaction (+ TransactionType, TransactionStatus, TransactionCategory, IncomeCategory, ExpenseCategory)
    user/            User, UserRole
    exception/       unchanged
    AuditedEntity (@MappedSuperclass createdAt/updatedAt) + its @EntityListeners class
  infrastructure/    IPlayerRepository, ISeasonBudgetRepository, IUserRepository, IAuditRecordRepository (extends JpaRepository<Entity, UUID>, only finders actually used) + I<Aggregate>EntityFactory interfaces and <Aggregate>EntityFactoryJPA (@Component) replacing domain/factory/*
  services/          validation/, computation/, audit/  (interface + <Name>Impl)
  application/       workflow services (interface + <Name>Impl, @Service), REST resource services, REST-RPC services, dtos/, exception/ (GlobalExceptionHandler, ErrorResponse)
```
Naming: `Default<X>` -> `<X>Impl`; repositories prefixed `I` like the professor.
Preserve existing table/column names and constraints (players, contracts, injuries, season_budgets, transactions with SINGLE_TABLE + discriminator `transaction_kind`, users, uk_* constraints, created_at/updated_at).

## Entity rules
- Annotate the domain classes directly with JPA (@Entity/@Table/@Id/@Column/@Enumerated(STRING)/@Embedded) + keep Bean Validation annotations on the same classes.
- Non-final fields, `protected` no-arg constructor; remove `reconstitute(...)` and private rebuild constructors; KEEP the rich behavior (addContract, addInjury, recoverInjury, addTransaction, reverseTransaction, status recalculation, remaining-budget rules).
- Roots Player and SeasonBudget: `@OneToMany(mappedBy=..., cascade=ALL, orphanRemoval=true)` to components; components have `@ManyToOne` back-references (Contract.player, Injury.player, Transaction.budget) replacing UUID FK fields. PlayerExpenseTransaction has `@ManyToOne Player` (no cascade). User has optional `@ManyToOne Player`.
- Avoid MultipleBagFetchException (two eager List bags): use `@Fetch(FetchMode.SUBSELECT)` or Sets, one approach, consistently. `spring.jpa.open-in-view=false` stays.
- Season: embedded value object with existing columns `season_start_year` / `season_end_year` and the existing unique constraint.

## Sprint 4 scope
In: JSON annotations on entities/DTOs (@JsonRootName, @JsonIgnoreProperties, @JsonProperty, @JsonManagedReference, @JsonBackReference); `@RestController` + `@RequestMapping` resource services over repositories; REST-RPC over workflow services; main class; application.properties; JUnit REST tests with RestTemplate; minimal Basic security.
Out (do NOT add): Spring Data REST/@RepositoryRestResource, HAL/HATEOAS, JWT, Swagger/OpenAPI, ModelMapper, XML, devtools, front-end, Docker, Flyway/Liquibase, new business features, new entities beyond AuditRecord.

## Global rules
- Only make changes required by the current stage prompt. No extra refactors, no "improvements" of business rules. Existing business behavior (roles, budget limits, one active contract per player, unique jersey number, injury -> UNAVAILABLE, income/expense reversal rules) must stay identical.
- No duplicated or dead code: grep for zero-reference classes before deleting; never keep two implementations of the same rule.
- Never run DROP/TRUNCATE/DELETE against `bazadate`. Do not push. Work on branch `sprint-4`, one commit per stage.
- Stop and ask before: adding any dependency not named in the stage prompt, changing DB name/port, changing a public business rule.
- Spring Boot 4 / Spring Security 7 differ from older versions (no WebSecurityConfigurerAdapter, starters renamed, e.g. `spring-boot-starter-webmvc`). When unsure of an API, inspect the actual dependency jars / compiler errors instead of guessing.
- After each numbered step print one line: `✅ Step N: <what was completed>`.
