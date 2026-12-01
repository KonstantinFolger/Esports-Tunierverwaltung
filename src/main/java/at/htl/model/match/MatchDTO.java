package at.htl.model.match;

import at.htl.model.team.TeamDTO;
import at.htl.workloads.match.MatchStatus;
import at.htl.workloads.match.MatchType;

import java.time.LocalDateTime;

public record MatchDTO(Long id, Long tournamentId, MatchType type, TeamDTO team1, TeamDTO team2,
                       LocalDateTime scheduledAt, MatchStatus status, Integer team1Score, Integer team2Score,
                       String groupName, Integer playoffRound, Integer bestOf) {
}
