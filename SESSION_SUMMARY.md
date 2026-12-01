# Session-Übergabe: Tournament Manager

## Projektstand

- Projekt: **Esports Tournament Manager** (DBI-Schulprojekt), Repository `/home/konstantinfolger/DBI/Esports-Tunierverwaltung`.
- Gearbeitet wird direkt auf `main`; das Team möchte keine Feature-Branches.
- Die Projektgrundlage wurde bereits vom Team committed: Quarkus 3.40.1.2, Java-Ziel 25, Maven Wrapper, PostgreSQL-Konfiguration und `docker-compose.yml`.
- Datenbank-Schema: `esports`; `application.properties` verwendet `drop-and-create`, PostgreSQL unter `localhost:5432` und CORS für den Angular-Client.
- Kein PostgreSQL-Container lief beim letzten Check. Die Integrationstests wurden daher nicht ausgeführt.
- Angular-Frontend liegt in `frontend/` (Commit 1530d13): Seiten Turnierliste, Turnierdetail (Teams, Matches, Tabelle, Match ansetzen, Ergebnis eintragen), Team anmelden, Teamdetail. DTO-Vertrag in `frontend/src/app/core/models.ts`, Calls in `core/api.service.ts`, Proxy `/api` → `localhost:8080`.

## Aktuelle Arbeit: Use Case „Team anmelden“

Der Assistent erstellt Backend-Boilerplate, DTOs, Service/Resource und Tests. **Das Team schreibt die JPA-Beziehungen, Composite-Key-Mappings, Inheritance-Mappings, `@Enumerated`-Entscheidungen und JPQL-Strings selbst.**

### Bestätigte Regeln

- `Person`-Inheritance: `JOINED`; `Match`-Inheritance später: `SINGLE_TABLE`.
- `MembershipRole`: `CAPTAIN`, `PLAYER`, `SUBSTITUTE`; höchstens ein aktiver Captain pro Team.
- Teamname und Tag sowie `Person.email` sind unique.
- Bereits vorhandener Teamname, Tag oder Personen-E-Mail: **409**; das betroffene Feld steht im JSON-Fehlerbody.
- Wiederholte E-Mail innerhalb eines Requests oder mehr als ein Captain: **400**.
- Unbekanntes Turnier: **404**; Turnier nicht `PLANNED`: **409**.
- `Team.foundedAt` bleibt Pflichtfeld und ist im Request `LocalDate` mit `@NotNull`/`@PastOrPresent`.
- Registrierung erstellt Team, Players, TeamMemberships und TournamentRegistration in einer Transaktion.
- Response: `TeamDTO`, **201 Created** über `/api/use-cases/register-team`.

### Angelegte Dateien

- Entities/Keys: `src/main/java/at/htl/workloads/person/Person.java`, `Player.java`; `src/main/java/at/htl/workloads/team/Team.java`, `TeamMembership.java`, `TeamMembershipId.java`; `src/main/java/at/htl/workloads/tournament/Tournament.java`, `TournamentRegistration.java`, `TournamentRegistrationId.java`.
- Enums: `MembershipRole.java`, `TournamentStatus.java`.
- DTOs: `src/main/java/at/htl/model/team/RegisterTeamRequest.java`, `RegisterTeamPlayerRequest.java`, `TeamDTO.java`.
- Repositories/Mapper/Service: Repositories und `Impl` für Person, Player, Team, TeamMembership, Tournament und TournamentRegistration; `PlayerMapper`, `TeamMapper`, `TeamRegistrationService` und `TeamRegistrationServiceImpl`.
- REST/Errors: `TeamRegistrationResource`, `DomainExceptionMapper`, `ConstraintViolationExceptionMapper`, `ErrorResponse` sowie Domain-Exception-Klassen.
- Tests: `src/test/java/at/htl/workloads/team/TeamRegistrationServiceTest.java`, `src/test/java/at/htl/api/TeamRegistrationResourceTest.java` und `TournamentTestDataFactory.java`.

## Umgesetzte Mappings (vormals studentische TODOs, auf Wunsch vom Assistenten erledigt)

- `Person`: `@Inheritance(strategy = JOINED)`.
- `TeamMembershipId`, `TournamentRegistrationId`: `@Embeddable`.
- `TeamMembership`: `@EmbeddedId` + `@MapsId("teamId")`/`@MapsId("playerId")` auf `@ManyToOne` zu `Team`/`Player`; `role` als `@Enumerated(EnumType.STRING)`.
- `TournamentRegistration`: `@EmbeddedId` + `@MapsId("tournamentId")`/`@MapsId("teamId")`.
- `Team.memberships`, `Player.memberships`, `Tournament.registrations`: `@OneToMany(mappedBy = ...)`; Hilfsmethoden `Team.addMembership(membership, player)` und `Tournament.addRegistration(registration, team)` halten beide Seiten synchron.
- `Tournament.status`: `@Enumerated(EnumType.STRING)`.
- **Neu (auf Wunsch vom Assistenten erstellt):** `workloads/venue/Venue` (name unique, city, capacity); `Tournament.venue` als optionales `@ManyToOne` (`venue_id`, LAZY).
- **Neu:** `workloads/match/Match` (abstrakt, Tabelle `tournament_match` – `match` vermieden, `@Inheritance(SINGLE_TABLE)`, `@DiscriminatorColumn("match_type")`), `GroupMatch` (`GROUP`, `groupName`), `PlayoffMatch` (`PLAYOFF`, `playoffRound`, `bestOf` als `Integer`, da SINGLE_TABLE-Spalten nullable sein müssen), `MatchStatus` (`SCHEDULED`, `FINISHED`, STRING). `Match` hat `@ManyToOne` zu Tournament sowie `homeTeam`/`awayTeam` mit eigenen `@JoinColumn`s; `recordResult(home, away)` setzt Score + `FINISHED`. `Tournament.matches` `@OneToMany(mappedBy="tournament")` + `@OrderBy("scheduledAt")`, Hilfsmethode `addMatch`.
- Entity-Anzahl jetzt 10: Person, Player, Team, TeamMembership, Tournament, TournamentRegistration, Venue, Match, GroupMatch, PlayoffMatch.
- JPQL: `select t from Team t where t.tag = :tag`, `... t.name = :name`, `select p from Person p where p.email = :email` (polymorph, findet alle Subtypen).
- `TeamRegistrationServiceImpl` verbindet Memberships und Registration über diese Hilfsmethoden.

## Tests / nächster Schritt

- PostgreSQL via `docker compose up -d` gestartet; `./mvnw test`: **11 Tests bestanden** (8 Service-Unit-Tests, 3 Resource-Integrationstests).
- Use Case „Team anmelden“ ist im Backend fertig und committed (c7d9db7 „first use case done“).
- Abgleich mit `Angabe.html` (JPA.05): 10 Entities erreicht (Grenzfall: zählt man abstrakte Match/Person nicht extra, ggf. eine weitere ergänzen), 1 von ≥3 komplexen Queries (Standings), Update-Use-Case erledigt (record-result), kein Delete-Endpunkt, `import.sql` hat Demo-Daten (s. u.). Client existiert. Vorhanden: `POST /api/use-cases/register-team`, `GET /api/tournaments`, `/{id}`, `/{id}/teams`, `/{id}/matches`, `/{id}/standings`. `POST /api/use-cases/record-result`. Es fehlen: `GET /api/teams/{id}`, `POST /api/use-cases/schedule-match`.
- Nach Venue/Match-Entities: neue Tests `src/test/java/at/htl/workloads/match/MatchTest.java` (Unit, `recordResult`) und `MatchPersistenceTest.java` (`@QuarkusTest` + `@TestTransaction`, SINGLE_TABLE-Roundtrip, Discriminator per Native Query). `./mvnw test`: 14/14 grün. Noch keine Repositories/DTOs/Endpoints für Venue/Match.
- Nächste Schritte: REST-Endpunkte fürs Frontend (siehe Liste oben), Schedule-Match/Record-Result-Use-Cases, ≥3 komplexe Queries (Standings group by, left join Teamanzahl, Criteria-Suche), PUT/DELETE, `import.sql`, Tests, Demo.

## Paket 1: Turnierliste (erledigt, nicht committed)

- `TournamentRepository.findAll()` (JPQL `select t from Tournament t order by t.startDate, t.name`, vom Assistenten auf Wunsch geschrieben).
- DTOs `model/venue/VenueDTO`, `model/tournament/TournamentDTO`; `VenueMapper`, `TournamentMapper` (`registeredTeams` vorerst `registrations.size()` – später durch left-join/count-Query ersetzbar = komplexe Query 1).
- `TournamentService`/`Impl` (`@Transactional` wegen Lazy-Loading im Mapper, 404 mit `field = "id"`), `api/TournamentResource`.
- `import.sql`: 3 Venues, 4 Turniere (PLANNED Winter Cup, RUNNING Vienna Masters, FINISHED Styrian Open, PLANNED Online ohne Venue), 4 Teams ohne Spieler, Registrierungen. Keine expliziten IDs, Referenzen über Subselects (IDENTITY bleibt synchron).
- Tests: `TournamentServiceTest` (3, Mockito), `TournamentResourceTest` (3, nutzt Seed-Daten). `./mvnw test`: 20/20 grün.

## Paket 2: Turnierdetail (erledigt, nicht committed)

- `GET /api/tournaments/{id}/teams` (`TeamRepository.findByTournament`, über TournamentRegistration, sortiert nach Name), `/{id}/matches` (`MatchRepository.findByTournament`, `join fetch` team1/team2), `/{id}/standings`; jeweils 404 bei unbekanntem Turnier.
- Standings = **komplexe Query 1** in `MatchRepositoryImpl.findStandings`: `select new StandingRow(...)` aus `GroupMatch` mit Entity-Join `join Team t on t.id = m.team1.id or t.id = m.team2.id`, `sum(case ...)` für played/wins/draws/Tore, `group by m.groupName, t.id, t.name, t.tag`. Alle Gruppenteilnehmer erscheinen (auch ohne beendetes Spiel). Losses und Punkte (3/1/0) im `MatchMapper`, Sortierung (Punkte, Tordifferenz, Tore, Name) und Gruppierung nach Gruppe im `TournamentServiceImpl`.
- Neu: `MatchType` (GROUP/PLAYOFF), `StandingRow` (Projektion), `MatchRepository`/`Impl`, `MatchMapper` (Pattern-Switch auf GroupMatch/PlayoffMatch), DTOs `model/match/MatchDTO`, `StandingRowDTO`, `GroupStandingDTO`. `TournamentServiceImpl` bekam TeamRepository, MatchRepository, TeamMapper, MatchMapper.
- `import.sql`: 5 Matches Vienna Masters (4 Gruppe A, 1 Playoff SCHEDULED), 4 Matches Styrian Open (alle FINISHED). Erwartete Tabelle Vienna: ALW 4, LNX 3, GRZ 1, DDR 0.
- Tests: `TournamentServiceTest` 7, `TournamentResourceTest` 8. `./mvnw test`: 29/29 grün.
- Damit funktioniert die Turnierdetail-Seite im Frontend (lädt alle 4 per `forkJoin`). Noch offen fürs Frontend: `GET /api/teams/{id}`, `POST /api/use-cases/schedule-match`, `POST /api/use-cases/record-result`. Seed-Teams haben noch keine Spieler.

- **Kein Heim/Gast:** Turniere finden an neutralen Orten statt. `Match` nutzt `team1`/`team2`, `team1Score`/`team2Score` (Spalten `team1_id`, `team2_id`, `team1_score`, `team2_score`), durchgängig in DTOs, `import.sql`, Tests und Frontend (`models.ts`, `api.service.ts`, Turnierdetail inkl. Labels „Team 1“/„Team 2“, `ScheduleMatchRequest.team1Id/team2Id`, `record-result` Body `{ matchId, team1Score, team2Score }`). 29/29 grün, `ng build` ok.
- `scoreFor`/`scoreAgainst` in Standings = Summe der Match-Scores (z. B. gewonnene Maps), keine „Tore“.

## Paket 3: Ergebnis eintragen = Update-Use-Case (erledigt, nicht committed)

- `POST /api/use-cases/record-result`, Body `RecordResultRequest { matchId, team1Score, team2Score }` (`@NotNull`, `@PositiveOrZero`), Antwort `MatchDTO` **200**.
- `MatchResultService`/`Impl` (`@Transactional`): lädt Match per `MatchRepository.findById` (`em.find(Match.class)`, polymorph), ändert die **managed Entity** über `Match.recordResult` – kein persist/merge.
- Regeln: Match unbekannt **404** (`matchId`); Match schon FINISHED **409**; Turnier FINISHED **409**; negativer Score **400** (Bean Validation); Playoff: Sieger muss genau `bestOf/2+1` haben, Verlierer weniger, sonst **400** (`team1Score`); Turnier PLANNED → wird beim ersten Ergebnis RUNNING (zweite managed Entity).
- `api/MatchResultResource` teilt sich `@Path("/api/use-cases")` mit `TeamRegistrationResource` (funktioniert).
- Tests: `MatchResultServiceTest` (6), `MatchResultResourceTest` (6, legt eigene Daten über `TournamentTestDataFactory.createGroupMatch/createPlayoffMatch` an, damit Seed-Daten für `TournamentResourceTest` unverändert bleiben). `./mvnw test`: 41/41 grün.
- Frontend: „Speichern“ auf der Turnierdetail-Seite funktioniert (Eingabe nur bei PLANNED/RUNNING sichtbar).

## Ergänzungen nach Aufgabenabgleich

- `GET /api/teams/{id}` liefert Teamdetails mit aktiven Mitgliedern für die bestehende Angular-Seite. `import.sql` legt fünf fiktive Spieler samt Mitgliedschaften an.
- `POST /api/use-cases/schedule-match`, `PUT /api/matches/{id}/schedule` und `DELETE /api/matches/{id}` ergänzen Ansetzen, Verschieben und Absagen. Änderungen und Löschungen sind auf angesetzte Matches in offenen Turnieren beschränkt.
- Drei komplexe Abfragen sind vorhanden: Gruppentabelle (JPQL), Teamdetails (Criteria mit Left-Fetch-Joins), Prüfung beider Turnieranmeldungen (Criteria mit Group By/Having).
- README enthält Startanleitung und Demoablauf. Neue REST-Integrationstests decken Teamdetails und den Match-Lebenszyklus ab. Der reguläre Build war in dieser Sitzung durch fehlende Maven-/npm-Abhängigkeiten blockiert. Docker war ebenfalls nicht zugänglich. Mit lokal vorhandenen JARs kompilierten alle Java-Quellen, und 23 Unit-Tests liefen direkt über JUnit erfolgreich. PostgreSQL-Integration und Angular-Build bleiben ungeprüft.
