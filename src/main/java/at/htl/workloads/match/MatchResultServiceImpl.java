package at.htl.workloads.match;

import at.htl.error.ConflictException;
import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.match.MatchDTO;
import at.htl.model.match.RecordResultRequest;
import at.htl.workloads.tournament.TournamentStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class MatchResultServiceImpl implements MatchResultService {

    private final MatchRepository matchRepository;
    private final MatchMapper matchMapper;

    public MatchResultServiceImpl(MatchRepository matchRepository, MatchMapper matchMapper) {
        this.matchRepository = matchRepository;
        this.matchMapper = matchMapper;
    }

    @Override
    @Transactional
    public MatchDTO recordResult(RecordResultRequest request) {
        var match = matchRepository.findByIdForUpdate(request.matchId())
                .orElseThrow(() -> new NotFoundException("matchId",
                        "Match " + request.matchId() + " does not exist"));

        if (match.getStatus() == MatchStatus.FINISHED) {
            throw new ConflictException("matchId", "Match " + match.getId() + " is already finished");
        }
        var tournament = match.getTournament();
        if (tournament.getStatus() == TournamentStatus.FINISHED) {
            throw new ConflictException("matchId", "Tournament " + tournament.getId() + " is already finished");
        }
        if (match instanceof PlayoffMatch playoffMatch) {
            validatePlayoffScore(playoffMatch, request.team1Score(), request.team2Score());
        }

        match.recordResult(request.team1Score(), request.team2Score());
        if (tournament.getStatus() == TournamentStatus.PLANNED) {
            tournament.setStatus(TournamentStatus.RUNNING);
        }
        return matchMapper.toDto(match);
    }

    private void validatePlayoffScore(PlayoffMatch match, int team1Score, int team2Score) {
        var winsNeeded = match.getBestOf() / 2 + 1;
        var winner = Math.max(team1Score, team2Score);
        var loser = Math.min(team1Score, team2Score);
        if (winner != winsNeeded || loser >= winsNeeded) {
            throw new InvalidRequestException("team1Score",
                    "Best of " + match.getBestOf() + " requires a winner with " + winsNeeded + " wins");
        }
    }
}
