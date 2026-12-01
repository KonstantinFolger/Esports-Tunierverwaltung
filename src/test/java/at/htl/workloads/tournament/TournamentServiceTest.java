package at.htl.workloads.tournament;

import at.htl.error.NotFoundException;
import at.htl.workloads.match.GroupMatch;
import at.htl.workloads.match.MatchMapper;
import at.htl.workloads.match.MatchRepository;
import at.htl.workloads.match.MatchType;
import at.htl.workloads.match.PlayoffMatch;
import at.htl.workloads.match.StandingRow;
import at.htl.workloads.team.Team;
import at.htl.workloads.team.TeamMapper;
import at.htl.workloads.team.TeamRepository;
import at.htl.workloads.venue.Venue;
import at.htl.workloads.venue.VenueMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TournamentServiceTest {

    @Mock
    TournamentRepository tournamentRepository;

    @Mock
    TeamRepository teamRepository;

    @Mock
    MatchRepository matchRepository;

    private TournamentService service;

    @BeforeEach
    void setUp() {
        var teamMapper = new TeamMapper();
        service = new TournamentServiceImpl(tournamentRepository, teamRepository, matchRepository,
                new TournamentMapper(new VenueMapper()), teamMapper, new MatchMapper(teamMapper));
    }

    @Test
    void findAllMapsVenueAndRegistrationCount() {
        var withVenue = tournament("Cup", TournamentStatus.PLANNED);
        withVenue.setVenue(new Venue("Arena", "Linz", 1000));
        withVenue.getRegistrations().add(new TournamentRegistration());
        withVenue.getRegistrations().add(new TournamentRegistration());
        var online = tournament("Online", TournamentStatus.RUNNING);
        when(tournamentRepository.findAll()).thenReturn(List.of(withVenue, online));

        var result = service.findAll();

        assertEquals(2, result.size());
        assertEquals("Linz", result.get(0).venue().city());
        assertEquals(2, result.get(0).registeredTeams());
        assertNull(result.get(1).venue());
        assertEquals(0, result.get(1).registeredTeams());
    }

    @Test
    void findByIdReturnsDto() {
        var tournament = tournament("Cup", TournamentStatus.FINISHED);
        tournament.setId(7L);
        when(tournamentRepository.findById(7L)).thenReturn(Optional.of(tournament));

        var result = service.findById(7L);

        assertEquals(7L, result.id());
        assertEquals(TournamentStatus.FINISHED, result.status());
    }

    @Test
    void findByIdThrowsNotFoundForUnknownId() {
        when(tournamentRepository.findById(99L)).thenReturn(Optional.empty());

        var exception = assertThrows(NotFoundException.class, () -> service.findById(99L));
        assertEquals("id", exception.field());
    }

    @Test
    void findTeamsReturnsRegisteredTeams() {
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament("Cup", TournamentStatus.PLANNED)));
        when(teamRepository.findByTournament(1L)).thenReturn(List.of(team(10L, "Alpha", "ALP")));

        var result = service.findTeams(1L);

        assertEquals(1, result.size());
        assertEquals("ALP", result.get(0).tag());
    }

    @Test
    void findMatchesMapsGroupAndPlayoffFields() {
        var tournament = tournament("Cup", TournamentStatus.RUNNING);
        tournament.setId(1L);
        var home = team(10L, "Alpha", "ALP");
        var away = team(11L, "Beta", "BET");
        var group = new GroupMatch(home, away, LocalDateTime.of(2026, 12, 1, 18, 0), "A");
        var playoff = new PlayoffMatch(away, home, LocalDateTime.of(2026, 12, 2, 18, 0), 2, 5);
        tournament.addMatch(group);
        tournament.addMatch(playoff);
        group.recordResult(2, 0);
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament));
        when(matchRepository.findByTournament(1L)).thenReturn(List.of(group, playoff));

        var result = service.findMatches(1L);

        assertEquals(MatchType.GROUP, result.get(0).type());
        assertEquals("A", result.get(0).groupName());
        assertNull(result.get(0).playoffRound());
        assertEquals(2, result.get(0).team1Score());
        assertEquals(1L, result.get(0).tournamentId());
        assertEquals(MatchType.PLAYOFF, result.get(1).type());
        assertNull(result.get(1).groupName());
        assertEquals(2, result.get(1).playoffRound());
        assertEquals(5, result.get(1).bestOf());
        assertEquals("BET", result.get(1).team1().tag());
    }

    @Test
    void findStandingsGroupsSortsAndCalculatesPoints() {
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament("Cup", TournamentStatus.RUNNING)));
        when(matchRepository.findStandings(1L)).thenReturn(List.of(
                new StandingRow("B", 4L, "Delta", "DEL", 1L, 0L, 0L, 0L, 1L),
                new StandingRow("A", 1L, "Alpha", "ALP", 2L, 1L, 0L, 3L, 2L),
                new StandingRow("A", 2L, "Beta", "BET", 2L, 1L, 1L, 2L, 1L),
                new StandingRow("A", 3L, "Gamma", "GAM", 2L, 0L, 1L, 1L, 3L),
                new StandingRow("B", 5L, "Echo", "ECH", 1L, 1L, 0L, 1L, 0L)));

        var result = service.findStandings(1L);

        assertEquals(2, result.size());
        assertEquals("A", result.get(0).groupName());
        var groupA = result.get(0).rows();
        assertEquals("Beta", groupA.get(0).teamName());
        assertEquals(4, groupA.get(0).points());
        assertEquals(0, groupA.get(0).losses());
        assertEquals("Alpha", groupA.get(1).teamName());
        assertEquals(3, groupA.get(1).points());
        assertEquals(1, groupA.get(1).losses());
        assertEquals("Gamma", groupA.get(2).teamName());
        assertEquals(1, groupA.get(2).points());
        assertEquals("B", result.get(1).groupName());
        assertEquals("Echo", result.get(1).rows().get(0).teamName());
    }

    @Test
    void subResourcesThrowNotFoundForUnknownTournament() {
        when(tournamentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.findTeams(99L));
        assertThrows(NotFoundException.class, () -> service.findMatches(99L));
        assertThrows(NotFoundException.class, () -> service.findStandings(99L));
    }

    private static Team team(Long id, String name, String tag) {
        var team = new Team(name, tag, LocalDate.of(2020, 1, 1));
        team.setId(id);
        return team;
    }

    private static Tournament tournament(String name, TournamentStatus status) {
        return new Tournament(name, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                new BigDecimal("1000.00"), status);
    }
}
