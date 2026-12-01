package at.htl.api;

import at.htl.model.team.TeamDetailDTO;
import at.htl.workloads.team.TeamDetailService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/teams")
@Produces(MediaType.APPLICATION_JSON)
public class TeamResource {
    private final TeamDetailService teams;

    public TeamResource(TeamDetailService teams) {
        this.teams = teams;
    }

    @GET
    @Path("/{id}")
    public TeamDetailDTO findById(@PathParam("id") Long id) {
        return teams.findById(id);
    }
}
