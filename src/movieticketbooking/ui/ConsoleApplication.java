package movieticketbooking.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import movieticketbooking.model.Booking;
import movieticketbooking.model.Movie;
import movieticketbooking.model.User;
import movieticketbooking.payment.CreditCardPayment;
import movieticketbooking.payment.DebitCardPayment;
import movieticketbooking.payment.NetBankingPayment;
import movieticketbooking.payment.PaytmWalletPayment;
import movieticketbooking.payment.PaymentMethod;
import movieticketbooking.service.AuthService;
import movieticketbooking.service.BookingService;

/** Text-based user interface for the Movie Ticket Booking System. */
public final class ConsoleApplication {
    private static final List<String> THEATRES = Arrays.asList("srivishnu", "galaxy", "asscars", "PVR");
    private static final List<String> SHOW_TIMES = Arrays.asList("7:00AM", "11:00AM", "2:00PM", "6:00PM", "9:00PM");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final Scanner scanner;
    private final AuthService authService;
    private final BookingService bookingService;

    public ConsoleApplication(AuthService authService, BookingService bookingService) {
        this.scanner = new Scanner(System.in);
        this.authService = authService;
        this.bookingService = bookingService;
    }

    public void run() {
        printWelcome();
        boolean running = true;
        while (running) {
            System.out.println("\n1. Register\n2. Login\n0. Exit");
            int choice = readInt("Choose an option: ", 0, 2);
            switch (choice) {
                case 1: register(); break;
                case 2: login(); break;
                case 0: running = false; break;
                default: break;
            }
        }
        System.out.println("Thank you for using Movie Ticket Booking System.");
    }

    private void register() {
        System.out.println("\n--- CUSTOMER REGISTRATION ---");
        String name = readNonEmpty("Full name: ");
        String email = readNonEmpty("Email: ");
        char[] password = readNonEmpty("Password (minimum 6 characters): ").toCharArray();
        try {
            authService.register(name, email, password);
            System.out.println("Registration successful. You can now log in.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Registration failed: " + ex.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void login() {
        System.out.println("\n--- CUSTOMER LOGIN ---");
        String email = readNonEmpty("Email: ");
        char[] password = readNonEmpty("Password: ").toCharArray();
        try {
            Optional<User> user = authService.login(email, password);
            if (!user.isPresent()) {
                System.out.println("Invalid email or password.");
                return;
            }
            System.out.println("Welcome, " + user.get().getFullName() + "!");
            customerMenu(user.get());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void customerMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n========== CUSTOMER MENU ==========");
            System.out.println("1. Book movie tickets");
            System.out.println("2. View my bookings");
            System.out.println("3. Cancel a booking");
            System.out.println("4. Logout");
            int choice = readInt("Choose an option: ", 1, 4);
            switch (choice) {
                case 1: bookTickets(user); break;
                case 2: showBookings(user); break;
                case 3: cancelBooking(user); break;
                case 4: loggedIn = false; System.out.println("You have been logged out."); break;
                default: break;
            }
        }
    }

    private void bookTickets(User user) {
        System.out.println("\n--- MOVIE SELECTION ---");
        List<Movie> movies = Movie.catalog();
        for (int i = 0; i < movies.size(); i++) {
            System.out.println((i + 1) + ". " + movies.get(i).getTitle()
                    + " | Ticket price: " + movies.get(i).getTicketPrice());
        }
        Movie movie = movies.get(readInt("Select movie: ", 1, movies.size()) - 1);

        System.out.println("\n--- THEATRE SELECTION ---");
        printOptions(THEATRES);
        String theatre = THEATRES.get(readInt("Select theatre: ", 1, THEATRES.size()) - 1);

        System.out.println("\n--- SHOW TIME SELECTION ---");
        printOptions(SHOW_TIMES);
        String showTime = SHOW_TIMES.get(readInt("Select show time: ", 1, SHOW_TIMES.size()) - 1);

        LocalDate date = readDate();
        int available = bookingService.getAvailableSeats(movie, theatre, showTime, date);
        System.out.println("Available tickets: " + available);
        int count = readInt("Number of tickets (1-9): ", 1, 9);
        if (count > available) {
            System.out.println("Not enough tickets are available. Booking was not created.");
            return;
        }
        int fare = movie.getTicketPrice() * count;
        System.out.println("Ticket price: " + movie.getTicketPrice());
        System.out.println("Total fare: " + fare);

        PaymentMethod paymentMethod = choosePaymentMethod();
        String confirm = readNonEmpty("Proceed with demo payment? (Y/N): ");
        if (!"Y".equalsIgnoreCase(confirm)) {
            System.out.println("Booking cancelled before payment. No seats were reserved.");
            return;
        }

        try {
            Booking booking = bookingService.createBooking(user, movie, theatre, showTime,
                    date, count, paymentMethod);
            printReceipt(booking);
        } catch (RuntimeException ex) {
            System.out.println("Booking could not be completed: " + ex.getMessage());
        }
    }

    private PaymentMethod choosePaymentMethod() {
        System.out.println("\n--- PAYMENT METHOD ---");
        System.out.println("1. Credit Card\n2. Debit Card\n3. Net Banking\n4. Paytm Wallet");
        int choice = readInt("Select payment method: ", 1, 4);
        switch (choice) {
            case 1: return new CreditCardPayment();
            case 2: return new DebitCardPayment();
            case 3: return new NetBankingPayment();
            default: return new PaytmWalletPayment();
        }
    }

    private void showBookings(User user) {
        List<Booking> bookings = bookingService.getBookingsFor(user);
        System.out.println("\n--- MY BOOKINGS ---");
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        for (Booking booking : bookings) printReceipt(booking);
    }

    private void cancelBooking(User user) {
        showBookings(user);
        String id = readNonEmpty("Enter the Booking ID to cancel (or type 0 to go back): ");
        if ("0".equals(id)) return;
        try {
            Booking booking = bookingService.cancelBooking(user, id.trim());
            System.out.println("Booking " + booking.getBookingId() + " has been cancelled.");
            System.out.println("The reserved seats have been returned to availability.");
        } catch (RuntimeException ex) {
            System.out.println("Cancellation failed: " + ex.getMessage());
        }
    }

    private LocalDate readDate() {
        while (true) {
            String value = readNonEmpty("Show date (dd-MM-yyyy): ");
            try {
                LocalDate date = LocalDate.parse(value, DATE_FORMAT);
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Please enter today or a future date.");
                } else return date;
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Example: 25-12-2026");
            }
        }
    }

    private void printReceipt(Booking b) {
        System.out.println("\n========================================");
        System.out.println("          MOVIE TICKET RECEIPT");
        System.out.println("========================================");
        System.out.println("Booking ID    : " + b.getBookingId());
        System.out.println("Customer      : " + b.getCustomerEmail());
        System.out.println("Movie         : " + b.getMovieTitle());
        System.out.println("Theatre       : " + b.getTheatre());
        System.out.println("Show date     : " + b.getShowDate().format(DATE_FORMAT));
        System.out.println("Show time     : " + b.getShowTime());
        System.out.println("Tickets       : " + b.getTicketCount());
        System.out.println("Total fare    : " + b.getTotalFare());
        System.out.println("Payment       : " + b.getPaymentMethod());
        System.out.println("Status        : " + b.getStatus());
        System.out.println("========================================");
    }

    private void printWelcome() {
        System.out.println("============================================");
        System.out.println("       MOVIE TICKET BOOKING SYSTEM");
        System.out.println("             TERMINAL VERSION");
        System.out.println("============================================");
        System.out.println("Book movie tickets from your command line.");
    }

    private void printOptions(List<String> options) {
        for (int i = 0; i < options.size(); i++) System.out.println((i + 1) + ". " + options.get(i));
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number between " + min + " and " + max + ".");
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }
}
