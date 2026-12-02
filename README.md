# Esports-Turnierverwaltung

Mit der Anwendung könnt ihr Teams für ein Turnier anmelden, Gruppen- und Playoff-Matches ansetzen, Ergebnisse eintragen und die Gruppentabelle anzeigen.

## Demo vorbereiten

Voraussetzungen sind Java ab Version 25, Docker mit Compose und Node.js. Die lokale Demo-Datenbank wird beim Start von Quarkus neu aufgebaut und mit `import.sql` befüllt. Verwendet dafür die lokale Demo-Datenbank.

1. Im Projektordner `docker compose up -d` und dann `./mvnw quarkus:dev` ausführen.
2. In einem zweiten Terminal ins Verzeichnis `frontend` wechseln. `npm ci` und danach `npm start` ausführen.
3. [Angular-App](http://localhost:4200) und bei Bedarf [Swagger UI](http://localhost:8080/q/swagger-ui/) öffnen.

## Demo (ca. 4 Minuten)

1. **Vienna Masters 2026** öffnen. Teams, Gruppenmatches, Playoffs und Tabelle zeigen. In den Teamdetails von **Linz Lynx** sieht man Captain und Spieler.
2. **Austrian Winter Cup 2026** öffnen. Ein Team mit einem neuen Namen, Tag und einer noch freien Spieler-E-Mail anmelden. Dabei entstehen Team, Spieler, Mitgliedschaften und Turnieranmeldung gemeinsam in einer Transaktion.
3. Beim Winter Cup ein Gruppenmatch zwischen Linz Lynx und Alpine Wolves ansetzen, etwa am 12. Dezember 2026 um 18:00 Uhr. Optional in Swagger mit `PUT /api/matches/{id}/schedule` und Body `{"scheduledAt":"2026-12-13T16:30:00"}` verschieben.
4. Über Angular ein Gruppenergebnis wie **2:1** speichern. Quarkus ändert das verwaltete Match, JPA schreibt die Änderung beim Commit in die Datenbank. Die Tabelle zeigt nun drei Punkte für das Siegerteam.
5. Ein zweites Match ansetzen und in Swagger mit `DELETE /api/matches/{id}` absagen. Nur angesetzte Matches sind verschiebbar und löschbar. Das abgeschlossene Gruppenspiel bleibt in der Tabelle.

## JPA in der Demo erklären

Das Datenmodell ist als ERD in [docs/ERD.md](docs/ERD.md) dokumentiert.

| Stelle | Was man daran zeigen kann |
| --- | --- |
| `Tournament → Match` | Master/Detail. Ein Turnier führt mehrere Matches. Die Fremdschlüssel liegen in der Match-Tabelle. |
| `TeamMembershipId` und `TournamentRegistrationId` | Zusammengesetzte Schlüssel. `@MapsId` übernimmt die IDs der verknüpften Entities in den eingebetteten Schlüssel. |
| `Person → Player` | `JOINED`. Basisdaten stehen in `person`, spielerspezifische Daten in `player`. Beide Zeilen haben dieselbe ID. |
| `Match → GroupMatch / PlayoffMatch` | `SINGLE_TABLE`. Der Discriminator `match_type` unterscheidet die Untertypen. Felder wie `best_of` müssen für andere Untertypen leer bleiben können. |
| Gruppentabelle | Typisierte JPQL-Abfrage mit `GROUP BY`, `SUM(CASE ...)` und einer Projektion je Team und Gruppe. |
| Teamdetail | Typisierte Criteria-Abfrage mit zwei `LEFT JOIN FETCH`. So erscheint auch ein Team ohne Mitglieder und die Spieler werden gemeinsam mit dem Team geladen. |
| Match ansetzen | Typisierte Criteria-Abfrage mit `GROUP BY` und `HAVING COUNT(DISTINCT ...)`. Sie prüft, ob beide Teams für das konkrete Turnier angemeldet sind. |

Angular ruft die Quarkus-Resources per JSON auf. Die Services prüfen die Regeln und setzen die Transaktionsgrenzen. Die Repositories greifen mit dem JPA-`EntityManager` auf PostgreSQL zu. DTOs definieren die Antworten an Angular.

Backend-Tests bei laufender lokaler Demo-Datenbank mit `./mvnw test` ausführen. Für den Frontend-Build im Verzeichnis `frontend` `npm run build` ausführen.
