package movieticketbooking.repository;

import java.time.LocalDate;

/** Defines seat availability operations for a movie show. */
public interface InventoryRepository {
    int getAvailableSeats(String movie, String theatre, String showTime, LocalDate date);
    boolean reserve(String movie, String theatre, String showTime, LocalDate date, int count);
    void release(String movie, String theatre, String showTime, LocalDate date, int count);
}
