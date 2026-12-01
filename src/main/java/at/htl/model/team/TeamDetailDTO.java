package at.htl.model.team;

import at.htl.workloads.team.MembershipRole;

import java.time.LocalDate;
import java.util.List;

public record TeamDetailDTO(Long id, String name, String tag, LocalDate foundedAt, List<Member> members) {
    public record Member(Long playerId, String firstName, String lastName, String nickname,
                         String country, MembershipRole role, LocalDate joinedAt) {}
}
