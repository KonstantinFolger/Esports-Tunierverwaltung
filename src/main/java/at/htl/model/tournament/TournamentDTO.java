package at.htl.model.tournament;

import at.htl.model.venue.VenueDTO;
import at.htl.workloads.tournament.TournamentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TournamentDTO(Long id, String name, LocalDate startDate, LocalDate endDate, BigDecimal prizePool,
                            TournamentStatus status, VenueDTO venue, int registeredTeams) {
}
