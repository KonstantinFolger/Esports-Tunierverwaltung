package at.htl.workloads.match;

import at.htl.workloads.team.Team;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MatchTest {

    private final Team home = new Team("Home", "HOM", LocalDate.of(2020, 1, 1));
    private final Team away = new Team("Away", "AWY", LocalDate.of(2021, 1, 1));

    @Test
    void newMatchIsScheduledWithoutScore() {
        var match = new GroupMatch(home, away, LocalDateTime.of(2026, 12, 5, 18, 0), "A");

        assertEquals(MatchStatus.SCHEDULED, match.getStatus());
        assertNull(match.getTeam1Score());
        assertNull(match.getTeam2Score());
    }

    @Test
    void recordResultStoresScoreAndFinishesMatch() {
        var match = new PlayoffMatch(home, away, LocalDateTime.of(2026, 12, 6, 20, 0), 1, 3);

        match.recordResult(2, 1);

        assertEquals(2, match.getTeam1Score());
        assertEquals(1, match.getTeam2Score());
        assertEquals(MatchStatus.FINISHED, match.getStatus());
    }
}
