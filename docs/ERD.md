# ERD – Esports-Turnierverwaltung

Physisches Datenmodell im Schema `esports` (PostgreSQL), abgeleitet aus den JPA-Entities. Spaltennamen folgen der `CamelCaseToUnderscoresNamingStrategy`.

```mermaid
erDiagram
    PERSON {
        bigint id PK
        varchar first_name "NOT NULL, 80"
        varchar last_name "NOT NULL, 80"
        varchar email UK "NOT NULL, 254"
    }

    PLAYER {
        bigint id PK, FK "= person.id (JOINED)"
        varchar nickname "NOT NULL, 40"
        varchar country "NOT NULL, 2"
        date birth_date "NOT NULL"
    }

    TEAM {
        bigint id PK
        varchar name UK "NOT NULL, 120"
        varchar tag UK "NOT NULL, 8"
        date founded_at "NOT NULL"
    }

    TEAM_MEMBERSHIP {
        bigint team_id PK, FK
        bigint player_id PK, FK
        date joined_at "NOT NULL"
        date left_at "nullable"
        varchar role "CAPTAIN | PLAYER | SUBSTITUTE"
    }

    VENUE {
        bigint id PK
        varchar name UK "NOT NULL, 120"
        varchar city "NOT NULL, 80"
        int capacity "NOT NULL"
    }

    TOURNAMENT {
        bigint id PK
        varchar name "NOT NULL, 120"
        date start_date "NOT NULL"
        date end_date "NOT NULL"
        numeric prize_pool "NOT NULL, 12,2"
        varchar status "PLANNED | RUNNING | FINISHED"
        bigint venue_id FK "nullable"
    }

    TOURNAMENT_REGISTRATION {
        bigint tournament_id PK, FK
        bigint team_id PK, FK
        timestamp registered_at "NOT NULL"
        int seed "nullable"
    }

    TOURNAMENT_MATCH {
        bigint id PK
        varchar match_type "Discriminator: GROUP | PLAYOFF"
        bigint tournament_id FK "NOT NULL"
        bigint team1_id FK "NOT NULL"
        bigint team2_id FK "NOT NULL"
        timestamp scheduled_at "NOT NULL"
        varchar status "SCHEDULED | FINISHED"
        int team1_score "nullable"
        int team2_score "nullable"
        varchar group_name "nur GROUP"
        int playoff_round "nur PLAYOFF"
        int best_of "nur PLAYOFF"
    }

    PERSON ||--o| PLAYER : "ist ein (JOINED)"
    PLAYER ||--o{ TEAM_MEMBERSHIP : "hat"
    TEAM ||--o{ TEAM_MEMBERSHIP : "hat"
    VENUE |o--o{ TOURNAMENT : "findet statt in"
    TOURNAMENT ||--o{ TOURNAMENT_REGISTRATION : "hat"
    TEAM ||--o{ TOURNAMENT_REGISTRATION : "meldet sich an"
    TOURNAMENT ||--o{ TOURNAMENT_MATCH : "führt"
    TEAM ||--o{ TOURNAMENT_MATCH : "team1"
    TEAM ||--o{ TOURNAMENT_MATCH : "team2"
```

## Erläuterungen

| Beziehung | Umsetzung |
| --- | --- |
| `person` → `player` | Vererbung mit `InheritanceType.JOINED`. `player.id` ist zugleich PK und FK auf `person.id`. |
| `team` ↔ `player` (n:m) | Assoziationsentity `team_membership` mit zusammengesetztem Schlüssel (`TeamMembershipId`, `@MapsId`) und eigenen Attributen (Rolle, Ein-/Austritt). |
| `tournament` ↔ `team` (n:m) | Assoziationsentity `tournament_registration` mit zusammengesetztem Schlüssel (`TournamentRegistrationId`, `@MapsId`), plus `registered_at` und `seed`. |
| `tournament` → `tournament_match` (1:n) | Master/Detail. Jedes Match gehört zu genau einem Turnier. |
| `team` → `tournament_match` (2× 1:n) | Jedes Match referenziert zwei Teams über `team1_id` und `team2_id`. |
| `Match` → `GroupMatch` / `PlayoffMatch` | Vererbung mit `SINGLE_TABLE`. Der Discriminator `match_type` unterscheidet die Untertypen; die typspezifischen Spalten sind nullable. |
| `venue` → `tournament` (1:n, optional) | Ein Turnier kann einem Austragungsort zugeordnet sein (`venue_id` nullable). |
