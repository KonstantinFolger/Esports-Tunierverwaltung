package at.htl.model.match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record RecordResultRequest(
        @NotNull Long matchId,
        @NotNull @PositiveOrZero Integer team1Score,
        @NotNull @PositiveOrZero Integer team2Score) {
}
