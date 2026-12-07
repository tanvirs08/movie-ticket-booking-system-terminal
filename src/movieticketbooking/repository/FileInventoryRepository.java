package movieticketbooking.repository;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Properties;

/** Persists show inventory locally. Initial capacities are based on the supplied db.sql data. */
public final class FileInventoryRepository implements InventoryRepository {
    private final Path file;
    private final Properties inventory = new Properties();

    public FileInventoryRepository(Path dataDirectory) {
        this.file = dataDirectory.resolve("inventory.properties");
        try {
            Files.createDirectories(dataDirectory);
            if (Files.exists(file)) {
                InputStream in = Files.newInputStream(file);
                try { inventory.load(in); } finally { in.close(); }
            } else {
                Files.createFile(file);
                save();
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot initialise seat inventory.", ex);
        }
    }

    @Override
    public synchronized int getAvailableSeats(String movie, String theatre, String showTime, LocalDate date) {
        String value = inventory.getProperty(key(movie, theatre, showTime, date));
        return value == null ? initialCapacity(theatre, showTime) : Integer.parseInt(value);
    }

    @Override
    public synchronized boolean reserve(String movie, String theatre, String showTime, LocalDate date, int count) {
        if (count <= 0) return false;
        String key = key(movie, theatre, showTime, date);
        int available = getAvailableSeats(movie, theatre, showTime, date);
        if (available < count) return false;
        inventory.setProperty(key, String.valueOf(available - count));
        save();
        return true;
    }

    @Override
    public synchronized void release(String movie, String theatre, String showTime, LocalDate date, int count) {
        String key = key(movie, theatre, showTime, date);
        int available = getAvailableSeats(movie, theatre, showTime, date);
        inventory.setProperty(key, String.valueOf(available + count));
        save();
    }

    private String key(String movie, String theatre, String showTime, LocalDate date) {
        return movie.trim().toLowerCase() + "|" + theatre.trim().toLowerCase() + "|"
                + showTime.trim().toLowerCase() + "|" + date;
    }

    private int initialCapacity(String theatre, String showTime) {
        String t = theatre.toLowerCase();
        String s = showTime.toUpperCase();
        if ("srivishnu".equals(t)) {
            if ("7:00AM".equals(s)) return 296;
            if ("11:00AM".equals(s)) return 250;
            if ("2:00PM".equals(s)) return 260;
            if ("6:00PM".equals(s)) return 250;
            if ("9:00PM".equals(s)) return 300;
        }
        if ("asscars".equals(t)) {
            if ("7:00AM".equals(s)) return 260;
            if ("11:00AM".equals(s)) return 300;
            if ("2:00PM".equals(s)) return 241;
            if ("6:00PM".equals(s)) return 350;
            if ("9:00PM".equals(s)) return 250;
        }
        if ("galaxy".equals(t)) {
            if ("7:00AM".equals(s)) return 250;
            if ("11:00AM".equals(s)) return 300;
            if ("2:00PM".equals(s)) return 250;
            if ("6:00PM".equals(s)) return 350;
            if ("9:00PM".equals(s)) return 250;
        }
        if ("pvr".equals(t)) {
            if ("7:00AM".equals(s)) return 255;
            if ("11:00AM".equals(s)) return 300;
            if ("2:00PM".equals(s)) return 250;
            if ("6:00PM".equals(s)) return 350;
            if ("9:00PM".equals(s)) return 250;
        }
        return 250;
    }

    private void save() {
        try {
            OutputStream out = Files.newOutputStream(file);
            try { inventory.store(out, "Movie Ticket Booking - available seats by movie/show/date"); }
            finally { out.close(); }
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot save seat inventory.", ex);
        }
    }
}
