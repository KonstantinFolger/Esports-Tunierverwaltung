package at.htl.workloads.match;

public record StandingRow(String groupName, Long teamId, String teamName, String tag, Long played, Long wins,
                          Long draws, Long scoreFor, Long scoreAgainst) {
}
