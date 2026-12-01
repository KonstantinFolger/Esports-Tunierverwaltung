package at.htl.workloads.match;

import at.htl.model.match.MatchDTO;
import at.htl.model.match.StandingRowDTO;
import at.htl.workloads.team.TeamMapper;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MatchMapper {

    private final TeamMapper teamMapper;

    public MatchMapper(TeamMapper teamMapper) {
        this.teamMapper = teamMapper;
    }

    public MatchDTO toDto(Match match) {
        MatchType type = null;
        String groupName = null;
        Integer playoffRound = null;
        Integer bestOf = null;
        switch (match) {
            case GroupMatch groupMatch -> {
                type = MatchType.GROUP;
                groupName = groupMatch.getGroupName();
            }
            case PlayoffMatch playoffMatch -> {
                type = MatchType.PLAYOFF;
                playoffRound = playoffMatch.getPlayoffRound();
                bestOf = playoffMatch.getBestOf();
            }
            default -> throw new IllegalStateException("Unknown match type " + match.getClass());
        }
        return new MatchDTO(
                match.getId(),
                match.getTournament().getId(),
                type,
                teamMapper.toDto(match.getTeam1()),
                teamMapper.toDto(match.getTeam2()),
                match.getScheduledAt(),
                match.getStatus(),
                match.getTeam1Score(),
                match.getTeam2Score(),
                groupName,
                playoffRound,
                bestOf);
    }

    public StandingRowDTO toDto(StandingRow row) {
        int played = row.played().intValue();
        int wins = row.wins().intValue();
        int draws = row.draws().intValue();
        return new StandingRowDTO(
                row.teamId(),
                row.teamName(),
                row.tag(),
                played,
                wins,
                draws,
                played - wins - draws,
                row.scoreFor().intValue(),
                row.scoreAgainst().intValue(),
                wins * 3 + draws);
    }
}
