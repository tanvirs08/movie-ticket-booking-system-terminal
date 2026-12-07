package movieticketbooking.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import movieticketbooking.model.User;

/** File-based user repository; each text field is Base64-encoded for safe delimiting. */
public final class FileUserRepository implements UserRepository {
    private final Path file;

    public FileUserRepository(Path dataDirectory) {
        this.file = dataDirectory.resolve("users.txt");
        createDataDirectory(dataDirectory);
        try {
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot create user data file.", ex);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        for (User user : readAll()) {
            if (user.getEmail().equalsIgnoreCase(email)) return Optional.of(user);
        }
        return Optional.empty();
    }

    @Override
    public void save(User user) {
        if (findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        List<String> lines = readLines();
        lines.add(encode(user.getFullName()) + "|" + encode(user.getEmail()) + "|"
                + user.getSalt() + "|" + user.getPasswordHash());
        writeLines(lines);
    }

    private List<User> readAll() {
        List<User> users = new ArrayList<User>();
        for (String line : readLines()) {
            String[] p = line.split("\\|", -1);
            if (p.length == 4) {
                try {
                    users.add(new User(decode(p[0]), decode(p[1]), p[2], p[3]));
                } catch (IllegalArgumentException ignored) {
                    // Skip malformed records rather than stopping the application.
                }
            }
        }
        return users;
    }

    private List<String> readLines() {
        try { return new ArrayList<String>(Files.readAllLines(file, StandardCharsets.UTF_8)); }
        catch (IOException ex) { throw new IllegalStateException("Cannot read user data.", ex); }
    }

    private void writeLines(List<String> lines) {
        try { Files.write(file, lines, StandardCharsets.UTF_8); }
        catch (IOException ex) { throw new IllegalStateException("Cannot save user data.", ex); }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
    private static void createDataDirectory(Path directory) {
        try { Files.createDirectories(directory); }
        catch (IOException ex) { throw new IllegalStateException("Cannot create data directory.", ex); }
    }
}
