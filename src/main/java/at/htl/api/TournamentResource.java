package at.htl.api;

import at.htl.model.match.GroupStandingDTO;
import at.htl.model.match.MatchDTO;
import at.htl.model.team.TeamDTO;
import at.htl.model.tournament.TournamentDTO;
import at.htl.workloads.tournament.TournamentService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/tournaments")
@Produces(MediaType.APPLICATION_JSON)
public class TournamentResource {

    private final TournamentService tournamentService;

    public TournamentResource(TournamentService tournamentService) {
        this.tournamentService = tournamentService;
    }

    @GET
    public List<TournamentDTO> findAll() {
        return tournamentService.findAll();
    }

    @GET
    @Path("/{id}")
    public TournamentDTO findById(@PathParam("id") Long id) {
        return tournamentService.findById(id);
    }

    @GET
    @Path("/{id}/teams")
    public List<TeamDTO> findTeams(@PathParam("id") Long id) {
        return tournamentService.findTeams(id);
    }

    @GET
    @Path("/{id}/matches")
    public List<MatchDTO> findMatches(@PathParam("id") Long id) {
        return tournamentService.findMatches(id);
    }

    @GET
    @Path("/{id}/standings")
    public List<GroupStandingDTO> findStandings(@PathParam("id") Long id) {
        return tournamentService.findStandings(id);
    }
}
