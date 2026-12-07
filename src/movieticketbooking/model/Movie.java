package movieticketbooking.model;

import java.util.Arrays;
import java.util.List;

/** Movie information used by the booking workflow. */
public final class Movie {
    private final String title;
    private final int ticketPrice;

    public Movie(String title, int ticketPrice) {
        this.title = title;
        this.ticketPrice = ticketPrice;
    }

    public String getTitle() { return title; }
    public int getTicketPrice() { return ticketPrice; }

    public static List<Movie> catalog() {
        // The titles and base ticket price follow the supplied GUI project.
        return Arrays.asList(
            new Movie("Robo 2", 100),
            new Movie("sahoo", 100),
            new Movie("arvandi sametha", 100)
        );
    }
}
