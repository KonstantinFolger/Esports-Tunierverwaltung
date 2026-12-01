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
        var builder = entityManager.getCriteriaBuilder();
        var query = builder.createQuery(Long.class);
        var registration = query.from(TournamentRegistration.class);
        var tournament = registration.get("tournament").<Long>get("id");
        var team = registration.get("team").<Long>get("id");
        query.select(tournament)
                .where(builder.equal(tournament, tournamentId), team.in(team1Id, team2Id))
                .groupBy(tournament)
                .having(builder.equal(builder.countDistinct(team), 2L));
        return !entityManager.createQuery(query).getResultList().isEmpty();
    }

    @Override
    public void add(TournamentRegistration registration) {
        entityManager.persist(registration);
    }
}
