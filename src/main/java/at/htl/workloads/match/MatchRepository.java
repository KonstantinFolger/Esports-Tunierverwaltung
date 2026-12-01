package at.htl.workloads.match;

import java.util.List;
import java.util.Optional;

public interface MatchRepository {

    void add(Match match);

    void remove(Match match);

    Optional<Match> findByIdForUpdate(Long id);

    List<Match> findByTournament(Long tournamentId);

    List<StandingRow> findStandings(Long tournamentId);
}
