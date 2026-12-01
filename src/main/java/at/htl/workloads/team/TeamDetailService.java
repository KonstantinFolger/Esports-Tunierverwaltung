package at.htl.workloads.team;

import at.htl.error.NotFoundException;
import at.htl.model.team.TeamDetailDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TeamDetailService {
    private final TeamRepository teams;
    private final TeamMapper mapper;

    public TeamDetailService(TeamRepository teams, TeamMapper mapper) {
        this.teams = teams;
        this.mapper = mapper;
    }

    @Transactional
    public TeamDetailDTO findById(Long id) {
        return teams.findWithMembers(id)
                .map(mapper::toDetailDto)
                .orElseThrow(() -> new NotFoundException("id", "Team " + id + " does not exist"));
    }
}
