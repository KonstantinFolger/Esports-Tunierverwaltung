package at.htl.api;

import at.htl.model.match.ScheduleMatchRequest;
import at.htl.workloads.match.MatchScheduleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/use-cases")
@Produces(MediaType.APPLICATION_JSON)
public class ScheduleMatchResource {
    private final MatchScheduleService matches;

    public ScheduleMatchResource(MatchScheduleService matches) {
        this.matches = matches;
    }

    @POST
    @Path("/schedule-match")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response schedule(@NotNull @Valid ScheduleMatchRequest request) {
        return Response.status(Response.Status.CREATED).entity(matches.schedule(request)).build();
    }
}
