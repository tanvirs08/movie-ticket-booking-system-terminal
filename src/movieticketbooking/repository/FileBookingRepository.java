package movieticketbooking.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import movieticketbooking.model.Booking;

/** Stores booking records in data/bookings.txt. */
public final class FileBookingRepository implements BookingRepository {
    private final Path file;

    public FileBookingRepository(Path dataDirectory) {
        this.file = dataDirectory.resolve("bookings.txt");
        try {
            Files.createDirectories(dataDirectory);
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot initialise booking data file.", ex);
        }
    }

    @Override
    public void save(Booking booking) {
        List<Booking> all = readAll();
        for (Booking existing : all) {
            if (existing.getBookingId().equals(booking.getBookingId())) {
                throw new IllegalArgumentException("Duplicate booking ID.");
            }
        }
        all.add(booking);
        writeAll(all);
    }

    @Override
    public void update(Booking booking) {
        List<Booking> all = readAll();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getBookingId().equals(booking.getBookingId())) {
                all.set(i, booking);
                found = true;
                break;
            }
        }
        if (!found) throw new IllegalArgumentException("Booking was not found.");
        writeAll(all);
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        for (Booking booking : readAll()) {
            if (booking.getBookingId().equalsIgnoreCase(bookingId)) return Optional.of(booking);
        }
        return Optional.empty();
    }

    @Override
    public List<Booking> findByCustomerEmail(String email) {
        List<Booking> result = new ArrayList<Booking>();
        for (Booking booking : readAll()) {
            if (booking.getCustomerEmail().equalsIgnoreCase(email)) result.add(booking);
        }
        return result;
    }

    private List<Booking> readAll() {
        List<Booking> bookings = new ArrayList<Booking>();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split("\\|", -1);
                if (p.length != 10) continue;
                try {
                    bookings.add(new Booking(p[0], decode(p[1]), decode(p[2]), decode(p[3]),
                            decode(p[4]), LocalDate.parse(p[5]), Integer.parseInt(p[6]),
                            Integer.parseInt(p[7]), decode(p[8]), p[9]));
                } catch (RuntimeException ignored) {
                    // Ignore a malformed line and continue reading other bookings.
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read booking data.", ex);
        }
        return bookings;
    }

    private void writeAll(List<Booking> bookings) {
        List<String> lines = new ArrayList<String>();
        for (Booking b : bookings) {
            lines.add(b.getBookingId() + "|" + encode(b.getCustomerEmail()) + "|"
                    + encode(b.getMovieTitle()) + "|" + encode(b.getTheatre()) + "|"
                    + encode(b.getShowTime()) + "|" + b.getShowDate() + "|"
                    + b.getTicketCount() + "|" + b.getTotalFare() + "|"
                    + encode(b.getPaymentMethod()) + "|" + b.getStatus());
        }
        try { Files.write(file, lines, StandardCharsets.UTF_8); }
        catch (IOException ex) { throw new IllegalStateException("Cannot save booking data.", ex); }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
