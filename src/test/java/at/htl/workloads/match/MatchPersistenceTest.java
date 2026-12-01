package at.htl.workloads.match;

import at.htl.workloads.team.Team;
import at.htl.workloads.tournament.Tournament;
import at.htl.workloads.tournament.TournamentStatus;
import at.htl.workloads.venue.Venue;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Checks the SINGLE_TABLE mapping: both match subclasses land in one table and come back
 * as the correct subclass. @TestTransaction rolls everything back after each test.
 */
@QuarkusTest
class MatchPersistenceTest {

    @Inject
    EntityManager entityManager;

    @Test
    @TestTransaction
    void groupAndPlayoffMatchesShareOneTableAndLoadAsCorrectSubclass() {
        var suffix = UUID.randomUUID().toString().substring(0, 4);
        var venue = new Venue("Arena " + suffix, "Linz", 5000);
        var tournament = new Tournament("Persistence test " + suffix, LocalDate.now(),
                LocalDate.now().plusDays(2), new BigDecimal("500.00"), TournamentStatus.RUNNING);
        tournament.setVenue(venue);
        var home = new Team("Home " + suffix, "H" + suffix, LocalDate.of(2020, 1, 1));
        var away = new Team("Away " + suffix, "A" + suffix, LocalDate.of(2021, 1, 1));

        var groupMatch = new GroupMatch(home, away, LocalDateTime.now().plusHours(1), "A");
        var playoffMatch = new PlayoffMatch(away, home, LocalDateTime.now().plusHours(3), 2, 3);
        tournament.addMatch(groupMatch);
        tournament.addMatch(playoffMatch);
        playoffMatch.recordResult(2, 1);

        entityManager.persist(venue);
        entityManager.persist(tournament);
        entityManager.persist(home);
        entityManager.persist(away);
        entityManager.persist(groupMatch);
        entityManager.persist(playoffMatch);
        entityManager.flush();
        entityManager.clear(); // force a real reload from the database

        // Polymorphic lookup via the abstract base class
        var loadedGroup = assertInstanceOf(GroupMatch.class,
                entityManager.find(Match.class, groupMatch.getId()));
        var loadedPlayoff = assertInstanceOf(PlayoffMatch.class,
                entityManager.find(Match.class, playoffMatch.getId()));

        assertEquals("A", loadedGroup.getGroupName());
        assertEquals(MatchStatus.SCHEDULED, loadedGroup.getStatus());
        assertEquals(home.getId(), loadedGroup.getHomeTeam().getId());
        assertEquals(away.getId(), loadedGroup.getAwayTeam().getId());

        assertEquals(2, loadedPlayoff.getPlayoffRound());
        assertEquals(3, loadedPlayoff.getBestOf());
        assertEquals(MatchStatus.FINISHED, loadedPlayoff.getStatus());
        assertEquals(2, loadedPlayoff.getHomeScore());

        // Both rows live in the same table, told apart by the discriminator column
        var groupType = entityManager.createNativeQuery(
                "select match_type from esports.tournament_match where id = :id", String.class)
                .setParameter("id", groupMatch.getId()).getSingleResult();
        var playoffRow = (Object[]) entityManager.createNativeQuery(
                "select match_type, group_name from esports.tournament_match where id = :id")
                .setParameter("id", playoffMatch.getId()).getSingleResult();
        assertEquals("GROUP", groupType);
        assertEquals("PLAYOFF", playoffRow[0]);
        assertNull(playoffRow[1]); // subclass columns of the other type stay NULL

        // Tournament side: venue and ordered matches
        var loadedTournament = entityManager.find(Tournament.class, tournament.getId());
        assertEquals("Linz", loadedTournament.getVenue().getCity());
        assertEquals(2, loadedTournament.getMatches().size());
        assertInstanceOf(GroupMatch.class, loadedTournament.getMatches().get(0));
    }
}
