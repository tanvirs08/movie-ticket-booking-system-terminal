package movieticketbooking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import movieticketbooking.model.Booking;
import movieticketbooking.model.Movie;
import movieticketbooking.model.User;
import movieticketbooking.payment.PaymentMethod;
import movieticketbooking.repository.BookingRepository;
import movieticketbooking.repository.InventoryRepository;

/** Coordinates booking, payment simulation, seat reservation and cancellation. */
public final class BookingService {
    private final BookingRepository bookings;
    private final InventoryRepository inventory;

    public BookingService(BookingRepository bookings, InventoryRepository inventory) {
        this.bookings = bookings;
        this.inventory = inventory;
    }

    public int getAvailableSeats(Movie movie, String theatre, String showTime, LocalDate date) {
        return inventory.getAvailableSeats(movie.getTitle(), theatre, showTime, date);
    }

    public Booking createBooking(User user, Movie movie, String theatre, String showTime,
            LocalDate date, int ticketCount, PaymentMethod paymentMethod) {
        if (ticketCount < 1 || ticketCount > 9) {
            throw new IllegalArgumentException("Ticket count must be between 1 and 9.");
        }
        int totalFare = movie.getTicketPrice() * ticketCount;
        boolean reserved = inventory.reserve(movie.getTitle(), theatre, showTime, date, ticketCount);
        if (!reserved) throw new IllegalStateException("Not enough seats are available for this show.");

        boolean paid;
        try {
            paid = paymentMethod.processPayment(totalFare);
        } catch (RuntimeException ex) {
            inventory.release(movie.getTitle(), theatre, showTime, date, ticketCount);
            throw ex;
        }
        if (!paid) {
            inventory.release(movie.getTitle(), theatre, showTime, date, ticketCount);
            throw new IllegalStateException("Payment was not completed; seats have been released.");
        }

        String id = "MTB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Booking booking = new Booking(id, user.getEmail(), movie.getTitle(), theatre,
                showTime, date, ticketCount, totalFare, paymentMethod.getName(), "CONFIRMED");
        try {
            bookings.save(booking);
        } catch (RuntimeException ex) {
            inventory.release(movie.getTitle(), theatre, showTime, date, ticketCount);
            throw ex;
        }
        return booking;
    }

    public List<Booking> getBookingsFor(User user) {
        return bookings.findByCustomerEmail(user.getEmail());
    }

    public Booking cancelBooking(User user, String bookingId) {
        Optional<Booking> found = bookings.findById(bookingId);
        if (!found.isPresent()) throw new IllegalArgumentException("Booking ID was not found.");
        Booking booking = found.get();
        if (!booking.getCustomerEmail().equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("You can cancel only your own booking.");
        }
        if (!booking.isActive()) throw new IllegalStateException("This booking is already cancelled.");

        booking.cancel();
        bookings.update(booking);
        inventory.release(booking.getMovieTitle(), booking.getTheatre(),
                booking.getShowTime(), booking.getShowDate(), booking.getTicketCount());
        return booking;
    }
}
