package at.htl.api;

import at.htl.workloads.match.GroupMatch;
import at.htl.workloads.match.Match;
import at.htl.workloads.match.PlayoffMatch;
import at.htl.workloads.team.Team;
import at.htl.workloads.tournament.Tournament;
import at.htl.workloads.tournament.TournamentStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.BiFunction;

@ApplicationScoped
public class TournamentTestDataFactory {

    private final EntityManager entityManager;

    public TournamentTestDataFactory(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public Long createPlannedTournament() {
        var today = LocalDate.now();
        var tournament = new Tournament("Registration test " + UUID.randomUUID(), today,
                today.plusDays(3), new BigDecimal("1000.00"), TournamentStatus.PLANNED);
        entityManager.persist(tournament);
        return tournament.getId();
    }

    @Transactional
    public Long createGroupMatch(TournamentStatus tournamentStatus) {
        return persistMatch(tournamentStatus, (team1, team2) ->
                new GroupMatch(team1, team2, LocalDateTime.now().plusHours(1), "A"));
    }

    @Transactional
    public Long createPlayoffMatch(TournamentStatus tournamentStatus, int bestOf) {
        return persistMatch(tournamentStatus, (team1, team2) ->
                new PlayoffMatch(team1, team2, LocalDateTime.now().plusHours(1), 1, bestOf));
    }

    @Transactional
    public TournamentStatus tournamentStatusOfMatch(Long matchId) {
        return entityManager.find(Match.class, matchId).getTournament().getStatus();
    }

    private Long persistMatch(TournamentStatus tournamentStatus,
                              BiFunction<Team, Team, Match> factory) {
        var token = UUID.randomUUID().toString().substring(0, 5);
        var today = LocalDate.now();
        var tournament = new Tournament("Result test " + token, today, today.plusDays(3),
                new BigDecimal("1000.00"), tournamentStatus);
        var team1 = new Team("First " + token, "F" + token, today.minusYears(1));
        var team2 = new Team("Second " + token, "S" + token, today.minusYears(1));
        var match = factory.apply(team1, team2);
        tournament.addMatch(match);
        entityManager.persist(tournament);
        entityManager.persist(team1);
        entityManager.persist(team2);
        entityManager.persist(match);
        return match.getId();
    }
}
