package at.htl.workloads.match;

import java.util.List;
import java.util.Optional;

public interface MatchRepository {

    Optional<Match> findById(Long id);

    List<Match> findByTournament(Long tournamentId);

    List<StandingRow> findStandings(Long tournamentId);
}
