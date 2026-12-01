package at.htl.model.match;

public record StandingRowDTO(Long teamId, String teamName, String tag, int played, int wins, int draws,
                             int losses, int scoreFor, int scoreAgainst, int points) {
}
