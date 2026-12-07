package movieticketbooking.repository;

import java.util.List;
import java.util.Optional;
import movieticketbooking.model.Booking;

/** Defines persistence operations for bookings. */
public interface BookingRepository {
    void save(Booking booking);
    void update(Booking booking);
    Optional<Booking> findById(String bookingId);
    List<Booking> findByCustomerEmail(String email);
}
