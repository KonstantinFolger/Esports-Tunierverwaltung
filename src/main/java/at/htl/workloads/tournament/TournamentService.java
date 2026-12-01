package at.htl.workloads.tournament;

import at.htl.model.match.GroupStandingDTO;
import at.htl.model.match.MatchDTO;
import at.htl.model.team.TeamDTO;
import at.htl.model.tournament.TournamentDTO;

import java.util.List;

public interface TournamentService {

    List<TournamentDTO> findAll();

    TournamentDTO findById(Long id);

    List<TeamDTO> findTeams(Long id);

    List<MatchDTO> findMatches(Long id);

    List<GroupStandingDTO> findStandings(Long id);
}
