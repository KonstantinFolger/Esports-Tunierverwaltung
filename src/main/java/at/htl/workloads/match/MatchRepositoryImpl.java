package at.htl.workloads.match;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MatchRepositoryImpl implements MatchRepository {

    private final EntityManager entityManager;

    public MatchRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void add(Match match) {
        entityManager.persist(match);
    }

    @Override
    public void remove(Match match) {
        entityManager.remove(match);
    }

    @Override
    public Optional<Match> findByIdForUpdate(Long id) {
        return Optional.ofNullable(entityManager.find(Match.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    @Override
    public List<Match> findByTournament(Long tournamentId) {
        return entityManager.createQuery("""
                        select m from Match m
                        join fetch m.team1
                        join fetch m.team2
                        where m.tournament.id = :tournamentId
                        order by m.scheduledAt, m.id
                        """, Match.class)
                .setParameter("tournamentId", tournamentId)
                .getResultList();
    }

    @Override
    public List<StandingRow> findStandings(Long tournamentId) {
        return entityManager.createQuery("""
                        select new at.htl.workloads.match.StandingRow(
                            m.groupName, t.id, t.name, t.tag,
                            sum(case when m.status = :finished then 1 else 0 end),
                            sum(case when m.status = :finished
                                      and ((m.team1.id = t.id and m.team1Score > m.team2Score)
                                        or (m.team2.id = t.id and m.team2Score > m.team1Score))
                                     then 1 else 0 end),
                            sum(case when m.status = :finished and m.team1Score = m.team2Score then 1 else 0 end),
                            sum(case when m.status <> :finished then 0
                                     when m.team1.id = t.id then m.team1Score
                                     else m.team2Score end),
                            sum(case when m.status <> :finished then 0
                                     when m.team1.id = t.id then m.team2Score
                                     else m.team1Score end))
                        from GroupMatch m
                        join Team t on t.id = m.team1.id or t.id = m.team2.id
                        where m.tournament.id = :tournamentId
                        group by m.groupName, t.id, t.name, t.tag
                        """, StandingRow.class)
                .setParameter("tournamentId", tournamentId)
                .setParameter("finished", MatchStatus.FINISHED)
                .getResultList();
    }
}
