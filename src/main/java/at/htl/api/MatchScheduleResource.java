package at.htl.api;

import at.htl.model.match.MatchDTO;
import at.htl.model.match.RescheduleMatchRequest;
import at.htl.workloads.match.MatchScheduleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/matches")
@Produces(MediaType.APPLICATION_JSON)
public class MatchScheduleResource {
    private final MatchScheduleService matches;

    public MatchScheduleResource(MatchScheduleService matches) {
        this.matches = matches;
    }

    @PUT
    @Path("/{id}/schedule")
    @Consumes(MediaType.APPLICATION_JSON)
    public MatchDTO reschedule(@PathParam("id") Long id, @NotNull @Valid RescheduleMatchRequest request) {
        return matches.reschedule(id, request.scheduledAt());
    }

    @DELETE
    @Path("/{id}")
    public void cancel(@PathParam("id") Long id) {
        matches.cancel(id);
    }
}
