package movieticketbooking.repository;

import java.util.Optional;
import movieticketbooking.model.User;

/** Defines how registered users are stored and retrieved. */
public interface UserRepository {
    Optional<User> findByEmail(String email);
    void save(User user);
}
