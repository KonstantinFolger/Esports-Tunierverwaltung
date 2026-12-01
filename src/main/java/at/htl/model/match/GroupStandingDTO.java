package at.htl.model.match;

import java.util.List;

public record GroupStandingDTO(String groupName, List<StandingRowDTO> rows) {
}
