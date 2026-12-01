package at.htl.workloads.team;

import java.util.List;
import java.util.Optional;

public interface TeamRepository {

    Optional<Team> findByTag(String tag);

    Optional<Team> findByName(String name);

    void add(Team team);

    List<Team> findByTournament(Long tournamentId);
}
