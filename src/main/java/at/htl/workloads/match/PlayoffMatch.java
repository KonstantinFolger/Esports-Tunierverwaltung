package at.htl.workloads.match;

import at.htl.workloads.team.Team;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("PLAYOFF")
public class PlayoffMatch extends Match {

    // Wrapper types: GROUP rows store NULL in these columns (SINGLE_TABLE).
    private Integer playoffRound;

    private Integer bestOf;

    public PlayoffMatch() {
    }

    public PlayoffMatch(Team homeTeam, Team awayTeam, LocalDateTime scheduledAt, int playoffRound, int bestOf) {
        super(homeTeam, awayTeam, scheduledAt);
        this.playoffRound = playoffRound;
        this.bestOf = bestOf;
    }

    public Integer getPlayoffRound() {
        return playoffRound;
    }

    public void setPlayoffRound(Integer playoffRound) {
        this.playoffRound = playoffRound;
    }

    public Integer getBestOf() {
        return bestOf;
    }

    public void setBestOf(Integer bestOf) {
        this.bestOf = bestOf;
    }
}
