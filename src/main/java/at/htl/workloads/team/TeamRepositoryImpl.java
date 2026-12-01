package at.htl.workloads.team;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.JoinType;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TeamRepositoryImpl implements TeamRepository {

    private final EntityManager entityManager;

    public TeamRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Team> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Team.class, id));
    }

    @Override
    public Optional<Team> findWithMembers(Long id) {
        var builder = entityManager.getCriteriaBuilder();
        var query = builder.createQuery(Team.class);
        var team = query.from(Team.class);
        team.fetch("memberships", JoinType.LEFT).fetch("player", JoinType.LEFT);
        query.select(team).distinct(true).where(builder.equal(team.get("id"), id));
        return entityManager.createQuery(query).getResultList().stream().findFirst();
    }

    @Override
    public Optional<Team> findByTag(String tag) {
        var query = entityManager.createQuery(
                "select t from Team t where t.tag = :tag",
                Team.class);
        query.setParameter("tag", tag);
        return query.getResultStream().findFirst();
    }

    @Override
    public Optional<Team> findByName(String name) {
        var query = entityManager.createQuery(
                "select t from Team t where t.name = :name",
                Team.class);
        query.setParameter("name", name);
        return query.getResultStream().findFirst();
    }

    @Override
    public void add(Team team) {
        entityManager.persist(team);
    }

    @Override
    public List<Team> findByTournament(Long tournamentId) {
        return entityManager.createQuery("""
                        select r.team from TournamentRegistration r
                        where r.tournament.id = :tournamentId
                        order by r.team.name
                        """, Team.class)
                .setParameter("tournamentId", tournamentId)
                .getResultList();
    }
}
