package at.htl.api;

import at.htl.model.match.MatchDTO;
import at.htl.model.match.RecordResultRequest;
import at.htl.workloads.match.MatchResultService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/use-cases")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MatchResultResource {

    private final MatchResultService matchResultService;

    public MatchResultResource(MatchResultService matchResultService) {
        this.matchResultService = matchResultService;
    }

    @POST
    @Path("/record-result")
    public MatchDTO recordResult(@NotNull @Valid RecordResultRequest request) {
        return matchResultService.recordResult(request);
    }
}
