package at.htl.workloads.match;

import at.htl.model.match.MatchDTO;
import at.htl.model.match.RecordResultRequest;

public interface MatchResultService {

    MatchDTO recordResult(RecordResultRequest request);
}
