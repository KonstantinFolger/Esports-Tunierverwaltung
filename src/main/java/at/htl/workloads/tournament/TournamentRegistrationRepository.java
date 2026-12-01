package at.htl.workloads.tournament;

public interface TournamentRegistrationRepository {

    boolean containsBothTeams(Long tournamentId, Long team1Id, Long team2Id);

    void add(TournamentRegistration registration);
}
