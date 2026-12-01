package at.htl.workloads.match;

import at.htl.workloads.team.Team;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("GROUP")
public class GroupMatch extends Match {

    // Nullable in the database because PLAYOFF rows share the table (SINGLE_TABLE).
    @Column(length = 20)
    private String groupName;

    public GroupMatch() {
    }

    public GroupMatch(Team homeTeam, Team awayTeam, LocalDateTime scheduledAt, String groupName) {
        super(homeTeam, awayTeam, scheduledAt);
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
}
