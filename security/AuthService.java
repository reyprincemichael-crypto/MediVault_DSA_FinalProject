package medivault.security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Demonstration authentication using salted PBKDF2 password hashes. */
public class AuthService {
    public static class User {
        private final String username;
        private final String role;
        private final byte[] salt;
        private final byte[] passwordHash;
        User(String username, String role, byte[] salt, byte[] passwordHash) {
            this.username = username; this.role = role;
            this.salt = salt; this.passwordHash = passwordHash;
        }
        public String getUsername() { return username; }
        public String getRole() { return role; }
    }

    private final Map<String, User> users = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    public AuthService() {
        // Demo accounts. Change these before any real deployment.
        addDemoUser("admin", "admin123", "ADMIN");
        addDemoUser("staff", "staff123", "CLINICIAN");
    }

    private void addDemoUser(String username, String password, String role) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        users.put(username, new User(username, role, salt, hash(password.toCharArray(), salt)));
    }

    public User login(String username, char[] password) {
        User user = users.get(username == null ? "" : username.trim());
        if (user == null || password == null) return null;
        byte[] candidate = hash(password, user.salt);
        boolean valid = MessageDigest.isEqual(candidate, user.passwordHash);
        Arrays.fill(candidate, (byte) 0);
        return valid ? user : null;
    }

    private byte[] hash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 120_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Password hashing is unavailable.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
