package movieticketbooking.model;

import java.time.LocalDate;

/** Stores the details and current status of one ticket booking. */
public final class Booking {
    private final String bookingId;
    private final String customerEmail;
    private final String movieTitle;
    private final String theatre;
    private final String showTime;
    private final LocalDate showDate;
    private final int ticketCount;
    private final int totalFare;
    private final String paymentMethod;
    private String status;

    public Booking(String bookingId, String customerEmail, String movieTitle,
            String theatre, String showTime, LocalDate showDate,
            int ticketCount, int totalFare, String paymentMethod, String status) {
        this.bookingId = bookingId;
        this.customerEmail = customerEmail;
        this.movieTitle = movieTitle;
        this.theatre = theatre;
        this.showTime = showTime;
        this.showDate = showDate;
        this.ticketCount = ticketCount;
        this.totalFare = totalFare;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public String getCustomerEmail() { return customerEmail; }
    public String getMovieTitle() { return movieTitle; }
    public String getTheatre() { return theatre; }
    public String getShowTime() { return showTime; }
    public LocalDate getShowDate() { return showDate; }
    public int getTicketCount() { return ticketCount; }
    public int getTotalFare() { return totalFare; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }

    public boolean isActive() { return "CONFIRMED".equals(status); }

    public void cancel() {
        if (!isActive()) {
            throw new IllegalStateException("Only confirmed bookings can be cancelled.");
        }
        status = "CANCELLED";
    }
}
