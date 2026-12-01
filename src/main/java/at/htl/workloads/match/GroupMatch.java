package at.htl.workloads.match;

import at.htl.workloads.team.Team;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("GROUP")
public class GroupMatch extends Match {

    @Column(length = 20)
    private String groupName;

    public GroupMatch() {
    }

    public GroupMatch(Team team1, Team team2, LocalDateTime scheduledAt, String groupName) {
        super(team1, team2, scheduledAt);
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
}
