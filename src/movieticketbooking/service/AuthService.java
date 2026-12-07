package movieticketbooking.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import movieticketbooking.model.User;
import movieticketbooking.repository.UserRepository;

/** Handles registration and login without exposing password storage details to the UI. */
public final class AuthService {
    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private final UserRepository users;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository users) { this.users = users; }

    public void register(String name, String email, char[] password) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required.");
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (password == null || password.length < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
        if (users.findByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        String hash = hashPassword(password, saltBytes);
        users.save(new User(name.trim(), email.trim().toLowerCase(), salt, hash));
    }

    public Optional<User> login(String email, char[] password) {
        Optional<User> found = users.findByEmail(email == null ? "" : email.trim());
        if (!found.isPresent() || password == null) return Optional.empty();
        User user = found.get();
        byte[] saltBytes = Base64.getDecoder().decode(user.getSalt());
        byte[] expected = Base64.getDecoder().decode(user.getPasswordHash());
        byte[] actual = Base64.getDecoder().decode(hashPassword(password, saltBytes));
        return MessageDigest.isEqual(expected, actual) ? found : Optional.<User>empty();
    }

    private String hashPassword(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(factory.generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing is not available on this Java runtime.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
