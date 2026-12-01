package at.htl.workloads.match;

import at.htl.error.ConflictException;
import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.match.RecordResultRequest;
import at.htl.workloads.team.Team;
import at.htl.workloads.team.TeamMapper;
import at.htl.workloads.tournament.Tournament;
import at.htl.workloads.tournament.TournamentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchResultServiceTest {

    @Mock
    MatchRepository matchRepository;

    private MatchResultService service;

    @BeforeEach
    void setUp() {
        service = new MatchResultServiceImpl(matchRepository, new MatchMapper(new TeamMapper()));
    }

    @Test
    void recordsResultOnManagedMatch() {
        var match = groupMatch(TournamentStatus.RUNNING);
        when(matchRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(match));

        var result = service.recordResult(new RecordResultRequest(1L, 3, 1));

        assertEquals(MatchStatus.FINISHED, match.getStatus());
        assertEquals(3, match.getTeam1Score());
        assertEquals(1, match.getTeam2Score());
        assertEquals(MatchStatus.FINISHED, result.status());
    }

    @Test
    void firstResultStartsPlannedTournament() {
        var match = groupMatch(TournamentStatus.PLANNED);
        when(matchRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(match));

        service.recordResult(new RecordResultRequest(1L, 0, 0));

        assertEquals(TournamentStatus.RUNNING, match.getTournament().getStatus());
    }

    @Test
    void unknownMatchThrowsNotFound() {
        when(matchRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.recordResult(new RecordResultRequest(1L, 1, 0)));
    }

    @Test
    void finishedMatchThrowsConflict() {
        var match = groupMatch(TournamentStatus.RUNNING);
        match.recordResult(1, 0);
        when(matchRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(match));

        assertThrows(ConflictException.class, () -> service.recordResult(new RecordResultRequest(1L, 2, 0)));
        assertEquals(1, match.getTeam1Score());
    }

    @Test
    void finishedTournamentThrowsConflict() {
        var match = groupMatch(TournamentStatus.FINISHED);
        when(matchRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(match));

        assertThrows(ConflictException.class, () -> service.recordResult(new RecordResultRequest(1L, 1, 0)));
        assertEquals(MatchStatus.SCHEDULED, match.getStatus());
    }

    @Test
    void playoffScoreMustMatchBestOf() {
        var match = playoffMatch(3);
        when(matchRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(match));

        assertThrows(InvalidRequestException.class, () -> service.recordResult(new RecordResultRequest(1L, 1, 1)));
        assertThrows(InvalidRequestException.class, () -> service.recordResult(new RecordResultRequest(1L, 3, 0)));
        assertThrows(InvalidRequestException.class, () -> service.recordResult(new RecordResultRequest(1L, 1, 0)));
        assertNull(match.getTeam1Score());

        service.recordResult(new RecordResultRequest(1L, 1, 2));
        assertEquals(MatchStatus.FINISHED, match.getStatus());
    }

    private static GroupMatch groupMatch(TournamentStatus status) {
        var match = new GroupMatch(team("Alpha", "ALP"), team("Beta", "BET"), LocalDateTime.now(), "A");
        tournament(status).addMatch(match);
        return match;
    }

    private static PlayoffMatch playoffMatch(int bestOf) {
        var match = new PlayoffMatch(team("Alpha", "ALP"), team("Beta", "BET"), LocalDateTime.now(), 1, bestOf);
        tournament(TournamentStatus.RUNNING).addMatch(match);
        return match;
    }

    private static Team team(String name, String tag) {
        return new Team(name, tag, LocalDate.of(2020, 1, 1));
    }

    private static Tournament tournament(TournamentStatus status) {
        return new Tournament("Cup", LocalDate.now(), LocalDate.now().plusDays(1), new BigDecimal("100.00"), status);
    }
}
