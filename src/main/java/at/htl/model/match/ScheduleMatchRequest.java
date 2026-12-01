package at.htl.model.match;

import at.htl.workloads.match.MatchType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ScheduleMatchRequest(
        @NotNull @Positive Long tournamentId,
        @NotNull @Positive Long team1Id,
        @NotNull @Positive Long team2Id,
        @NotNull LocalDateTime scheduledAt,
        @NotNull MatchType type,
        @Size(max = 20) String groupName,
        @Positive Integer playoffRound,
        @Positive Integer bestOf) {}
