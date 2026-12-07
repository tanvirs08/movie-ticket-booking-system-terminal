package movieticketbooking;

import java.nio.file.Paths;
import movieticketbooking.repository.BookingRepository;
import movieticketbooking.repository.FileBookingRepository;
import movieticketbooking.repository.FileInventoryRepository;
import movieticketbooking.repository.FileUserRepository;
import movieticketbooking.repository.InventoryRepository;
import movieticketbooking.repository.UserRepository;
import movieticketbooking.service.AuthService;
import movieticketbooking.service.BookingService;
import movieticketbooking.ui.ConsoleApplication;

/** Application entry point. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        java.nio.file.Path dataDirectory = Paths.get("data");
        UserRepository userRepository = new FileUserRepository(dataDirectory);
        BookingRepository bookingRepository = new FileBookingRepository(dataDirectory);
        InventoryRepository inventoryRepository = new FileInventoryRepository(dataDirectory);

        AuthService authService = new AuthService(userRepository);
        BookingService bookingService = new BookingService(bookingRepository, inventoryRepository);
        new ConsoleApplication(authService, bookingService).run();
    }
}
