package at.htl.workloads.match;

import at.htl.error.ConflictException;
import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.match.MatchDTO;
import at.htl.model.match.ScheduleMatchRequest;
import at.htl.workloads.team.Team;
import at.htl.workloads.team.TeamRepository;
import at.htl.workloads.tournament.Tournament;
import at.htl.workloads.tournament.TournamentRegistrationRepository;
import at.htl.workloads.tournament.TournamentRepository;
import at.htl.workloads.tournament.TournamentStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;

@ApplicationScoped
public class MatchScheduleService {
    private final TournamentRepository tournaments;
    private final TournamentRegistrationRepository registrations;
    private final TeamRepository teams;
    private final MatchRepository matches;
    private final MatchMapper mapper;

    public MatchScheduleService(TournamentRepository tournaments, TournamentRegistrationRepository registrations,
                                TeamRepository teams, MatchRepository matches, MatchMapper mapper) {
        this.tournaments = tournaments;
        this.registrations = registrations;
        this.teams = teams;
        this.matches = matches;
        this.mapper = mapper;
    }

    @Transactional
    public MatchDTO schedule(ScheduleMatchRequest request) {
        var tournament = tournaments.findById(request.tournamentId())
                .orElseThrow(() -> new NotFoundException("tournamentId", "Tournament does not exist"));
        requireOpen(tournament);
        validateDate(tournament, request.scheduledAt());

        if (request.team1Id().equals(request.team2Id())) {
            throw new InvalidRequestException("team2Id", "Choose two different teams");
        }
        if (!registrations.containsBothTeams(request.tournamentId(), request.team1Id(), request.team2Id())) {
            throw new InvalidRequestException("team2Id", "Both teams must be registered for this tournament");
        }

        var team1 = teams.findById(request.team1Id())
                .orElseThrow(() -> new NotFoundException("team1Id", "Team does not exist"));
        var team2 = teams.findById(request.team2Id())
                .orElseThrow(() -> new NotFoundException("team2Id", "Team does not exist"));
        var match = createMatch(request, team1, team2);
        tournament.addMatch(match);
        matches.add(match);
        return mapper.toDto(match);
    }

    @Transactional
    public MatchDTO reschedule(Long id, LocalDateTime scheduledAt) {
        var match = requireScheduledMatch(id);
        validateDate(match.getTournament(), scheduledAt);
        match.setScheduledAt(scheduledAt);
        return mapper.toDto(match);
    }

    @Transactional
    public void cancel(Long id) {
        var match = requireScheduledMatch(id);
        match.getTournament().getMatches().remove(match);
        matches.remove(match);
    }

    private Match requireScheduledMatch(Long id) {
        var match = matches.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("matchId", "Match " + id + " does not exist"));
        requireOpen(match.getTournament());
        if (match.getStatus() != MatchStatus.SCHEDULED) {
            throw new ConflictException("matchId", "Only scheduled matches can be changed or cancelled");
        }
        return match;
    }

    private void requireOpen(Tournament tournament) {
        if (tournament.getStatus() == TournamentStatus.FINISHED) {
            throw new ConflictException("tournamentId", "Tournament is already finished");
        }
    }

    private void validateDate(Tournament tournament, LocalDateTime scheduledAt) {
        var date = scheduledAt.toLocalDate();
        if (date.isBefore(tournament.getStartDate()) || date.isAfter(tournament.getEndDate())) {
            throw new InvalidRequestException("scheduledAt", "Match must take place during the tournament");
        }
    }

    private Match createMatch(ScheduleMatchRequest request, Team team1, Team team2) {
        if (request.type() == MatchType.GROUP) {
            if (request.groupName() == null || request.groupName().isBlank()) {
                throw new InvalidRequestException("groupName", "Group name is required");
            }
            return new GroupMatch(team1, team2, request.scheduledAt(), request.groupName().strip());
        }
        if (request.playoffRound() == null) {
            throw new InvalidRequestException("playoffRound", "Playoff round is required");
        }
        if (request.bestOf() == null || request.bestOf() % 2 == 0) {
            throw new InvalidRequestException("bestOf", "Best of must be a positive odd number");
        }
        return new PlayoffMatch(team1, team2, request.scheduledAt(), request.playoffRound(), request.bestOf());
    }
}
