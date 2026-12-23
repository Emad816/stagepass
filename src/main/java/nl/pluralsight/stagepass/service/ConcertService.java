package nl.pluralsight.stagepass.service;

import nl.pluralsight.stagepass.model.Booking;
import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.model.ConcertSummary;
import nl.pluralsight.stagepass.repository.BookingRepository;
import nl.pluralsight.stagepass.repository.ConcertRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ConcertService {

    private final ConcertRepository concertRepository;
    private final BookingRepository bookingRepository;

    public ConcertService(ConcertRepository concertRepository, BookingRepository bookingRepository) {
        this.concertRepository = concertRepository;
        this.bookingRepository = bookingRepository;
    }

    // Returns concert summary
    public Optional<ConcertSummary> getConcertSummary(Long concertId) {
        Optional<Concert> result = concertRepository.findById(concertId);

        // Check if concert exist first
        if (result.isEmpty()) {
            return Optional.empty();
        }
        Concert concert = result.get();

        // Get all bookings of the concert
        List<Booking> bookings = bookingRepository.findByConcertId(concertId);

        int seatsBooked = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        // Loop through bookings to get total seats booked and total revenue
        for (Booking booking : bookings) {
            seatsBooked += booking.getNumberOfTickets();
            totalRevenue = totalRevenue.add(booking.getTotalPrice());
        }

        return Optional.of(new ConcertSummary(concertId, concert.getTitle(), concert.getTotalSeats(),
                seatsBooked, concert.getAvailableSeats(), totalRevenue));
    }

    public List<Concert> getAllConcerts() {
        return concertRepository.findAll();
    }

    public Optional<Concert> getConcertById(Long id) {
        return concertRepository.findById(id);
    }

    public List<Concert> getConcertsByArtist(Long id) {

        return concertRepository.findByArtistId(id);
    }

    public List<Concert> getUpcomingConcerts() {

    return concertRepository.findByDateAfterOrderByDateAsc(LocalDate.now());
    }

    public Concert createConcert(Concert concert) {
        return concertRepository.save(concert);
    }

    public Optional<Concert> updateConcert(Long id, Concert updatedConcert) {
        return concertRepository.findById(id).map(existing -> {
            existing.setTitle(updatedConcert.getTitle());
            existing.setDate(updatedConcert.getDate());
            existing.setArtist(updatedConcert.getArtist());
            existing.setVenue(updatedConcert.getVenue());
            existing.setTotalSeats(updatedConcert.getTotalSeats());
            existing.setAvailableSeats(updatedConcert.getAvailableSeats());
            existing.setTicketPrice(updatedConcert.getTicketPrice());
            return concertRepository.save(existing);
        });
    }

    public boolean deleteConcert(Long id) {
        if (concertRepository.existsById(id)) {
            concertRepository.deleteById(id);
            return true;
        }
        return false;
    }


}
