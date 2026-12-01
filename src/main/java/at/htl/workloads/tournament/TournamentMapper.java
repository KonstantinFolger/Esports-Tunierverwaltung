package at.htl.workloads.tournament;

import at.htl.model.tournament.TournamentDTO;
import at.htl.workloads.venue.VenueMapper;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TournamentMapper {

    private final VenueMapper venueMapper;

    public TournamentMapper(VenueMapper venueMapper) {
        this.venueMapper = venueMapper;
    }

    public TournamentDTO toDto(Tournament tournament) {
        return new TournamentDTO(
                tournament.getId(),
                tournament.getName(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getPrizePool(),
                tournament.getStatus(),
                venueMapper.toDto(tournament.getVenue()),
                tournament.getRegistrations().size());
    }
}
