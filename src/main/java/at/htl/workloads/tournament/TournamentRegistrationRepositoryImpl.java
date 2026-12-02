package at.htl.workloads.tournament;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class TournamentRegistrationRepositoryImpl implements TournamentRegistrationRepository {

    private final EntityManager entityManager;

    public TournamentRegistrationRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public boolean containsBothTeams(Long tournamentId, Long team1Id, Long team2Id) {
        var matchingTournaments = entityManager.createQuery("""
                        select r.tournament.id from TournamentRegistration r
                        where r.tournament.id = :tournamentId
                          and r.team.id in (:team1Id, :team2Id)
                        group by r.tournament.id
                        having count(distinct r.team.id) = 2
                        """, Long.class)
                .setParameter("tournamentId", tournamentId)
                .setParameter("team1Id", team1Id)
                .setParameter("team2Id", team2Id)
                .getResultList();

        return !matchingTournaments.isEmpty();
    }

    @Override
    public void add(TournamentRegistration registration) {
        entityManager.persist(registration);
    }
}
