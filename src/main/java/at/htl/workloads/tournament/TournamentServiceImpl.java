package at.htl.workloads.tournament;

import at.htl.error.NotFoundException;
import at.htl.model.match.GroupStandingDTO;
import at.htl.model.match.MatchDTO;
import at.htl.model.match.StandingRowDTO;
import at.htl.model.team.TeamDTO;
import at.htl.model.tournament.TournamentDTO;
import at.htl.workloads.match.MatchMapper;
import at.htl.workloads.match.MatchRepository;
import at.htl.workloads.team.TeamMapper;
import at.htl.workloads.team.TeamRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@ApplicationScoped
public class TournamentServiceImpl implements TournamentService {

    private static final Comparator<StandingRowDTO> STANDING_ORDER = Comparator
            .comparingInt(StandingRowDTO::points).reversed()
            .thenComparing(Comparator.comparingInt(
                    (StandingRowDTO row) -> row.scoreFor() - row.scoreAgainst()).reversed())
            .thenComparing(Comparator.comparingInt(StandingRowDTO::scoreFor).reversed())
            .thenComparing(StandingRowDTO::teamName);

    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final TournamentMapper tournamentMapper;
    private final TeamMapper teamMapper;
    private final MatchMapper matchMapper;

    public TournamentServiceImpl(TournamentRepository tournamentRepository, TeamRepository teamRepository,
                                 MatchRepository matchRepository, TournamentMapper tournamentMapper,
                                 TeamMapper teamMapper, MatchMapper matchMapper) {
        this.tournamentRepository = tournamentRepository;
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
        this.tournamentMapper = tournamentMapper;
        this.teamMapper = teamMapper;
        this.matchMapper = matchMapper;
    }

    @Override
    @Transactional
    public List<TournamentDTO> findAll() {
        return tournamentRepository.findAll().stream()
                .map(tournamentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public TournamentDTO findById(Long id) {
        return tournamentMapper.toDto(requireTournament(id));
    }

    @Override
    @Transactional
    public List<TeamDTO> findTeams(Long id) {
        requireTournament(id);
        return teamRepository.findByTournament(id).stream()
                .map(teamMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public List<MatchDTO> findMatches(Long id) {
        requireTournament(id);
        return matchRepository.findByTournament(id).stream()
                .map(matchMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public List<GroupStandingDTO> findStandings(Long id) {
        requireTournament(id);
        Map<String, List<StandingRowDTO>> rowsByGroup = new TreeMap<>();
        for (var row : matchRepository.findStandings(id)) {
            rowsByGroup.computeIfAbsent(row.groupName(), group -> new ArrayList<>())
                    .add(matchMapper.toDto(row));
        }
        return rowsByGroup.entrySet().stream()
                .map(entry -> new GroupStandingDTO(entry.getKey(),
                        entry.getValue().stream().sorted(STANDING_ORDER).toList()))
                .toList();
    }

    private Tournament requireTournament(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("id", "Tournament " + id + " does not exist"));
    }
}
