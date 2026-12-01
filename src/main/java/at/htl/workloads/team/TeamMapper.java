package at.htl.workloads.team;

import at.htl.model.team.RegisterTeamRequest;
import at.htl.model.team.TeamDTO;
import at.htl.model.team.TeamDetailDTO;

import java.util.Comparator;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TeamMapper {

    public Team toEntity(RegisterTeamRequest request) {
        return new Team(request.name(), request.tag(), request.foundedAt());
    }

    public TeamDetailDTO toDetailDto(Team team) {
        var members = team.getMemberships().stream()
                .filter(membership -> membership.getLeftAt() == null)
                .map(membership -> {
                    var player = membership.getPlayer();
                    return new TeamDetailDTO.Member(player.getId(), player.getFirstName(), player.getLastName(),
                            player.getNickname(), player.getCountry(), membership.getRole(), membership.getJoinedAt());
                })
                .sorted(Comparator.comparing(TeamDetailDTO.Member::role)
                        .thenComparing(TeamDetailDTO.Member::nickname)
                        .thenComparing(TeamDetailDTO.Member::playerId))
                .toList();
        return new TeamDetailDTO(team.getId(), team.getName(), team.getTag(), team.getFoundedAt(), members);
    }

    public TeamDTO toDto(Team team) {
        return new TeamDTO(team.getId(), team.getName(), team.getTag());
    }
}
