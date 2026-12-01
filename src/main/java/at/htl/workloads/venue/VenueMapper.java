package at.htl.workloads.venue;

import at.htl.model.venue.VenueDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VenueMapper {

    public VenueDTO toDto(Venue venue) {
        if (venue == null) {
            return null;
        }
        return new VenueDTO(venue.getId(), venue.getName(), venue.getCity(), venue.getCapacity());
    }
}
