package vn.huythien.store;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final JdbcTemplate jdbc;

    public AccountService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public AuthResult register(AccountRequest request) {
        var email = normalizeEmail(request.email());
        var name = request.name() == null ? "" : request.name().trim();
        var phone = request.phone() == null ? "" : request.phone().trim();
        if (name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập họ tên.");
        if (phone.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập số điện thoại.");

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        String passwordHash = hash(request.password(), salt);
        try {
            Long id = jdbc.queryForObject("""
                    INSERT INTO accounts (name, email, phone, password_hash, password_salt, created_at)
                    VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                    """, Long.class, name, email, phone, passwordHash, encodedSalt, Instant.now().toString());
            return createSession(id, name, email, phone);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email này đã được đăng ký.");
        }
    }

    @Transactional
    public AuthResult login(AccountRequest request) {
        var email = normalizeEmail(request.email());
        var rows = jdbc.query("""
                SELECT id, name, email, phone, password_hash, password_salt
                FROM accounts WHERE email = ?
                """, (row, index) -> new StoredAccount(row.getLong("id"), row.getString("name"),
                row.getString("email"), row.getString("phone"), row.getString("password_hash"),
                row.getString("password_salt")), email);
        if (rows.isEmpty()) throw invalidCredentials();
        var account = rows.getFirst();
        byte[] salt = Base64.getDecoder().decode(account.salt());
        if (!MessageDigest.isEqual(HexFormat.of().parseHex(account.passwordHash()),
                HexFormat.of().parseHex(hash(request.password(), salt)))) {
            throw invalidCredentials();
        }
        return createSession(account.id(), account.name(), account.email(), account.phone());
    }

    public AccountView me(String bearerToken) {
        if (bearerToken == null || bearerToken.isBlank()) throw unauthorized();
        String tokenHash = sha256(bearerToken);
        var rows = jdbc.query("""
                SELECT a.id, a.name, a.email, a.phone
                FROM account_sessions s JOIN accounts a ON a.id = s.account_id
                WHERE s.token_hash = ? AND s.expires_at > ?
                """, (row, index) -> new AccountView(row.getLong("id"), row.getString("name"),
                row.getString("email"), row.getString("phone")), tokenHash, Instant.now().toString());
        if (rows.isEmpty()) throw unauthorized();
        return rows.getFirst();
    }

    public void logout(String bearerToken) {
        if (bearerToken != null && !bearerToken.isBlank()) {
            jdbc.update("DELETE FROM account_sessions WHERE token_hash = ?", sha256(bearerToken));
        }
    }

    private AuthResult createSession(long id, String name, String email, String phone) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        jdbc.update("DELETE FROM account_sessions WHERE expires_at <= ?", Instant.now().toString());
        jdbc.update("INSERT INTO account_sessions (token_hash, account_id, expires_at) VALUES (?, ?, ?)",
                sha256(token), id, Instant.now().plus(30, ChronoUnit.DAYS).toString());
        return new AuthResult(token, new AccountView(id, name, email, phone));
    }

    private static String hash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        try {
            return HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException("Không thể xử lý mật khẩu.", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập đã hết hạn.");
    }

    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu chưa chính xác.");
    }

    private record StoredAccount(long id, String name, String email, String phone,
                                 String passwordHash, String salt) { }
    public record AccountView(long id, String name, String email, String phone) { }
    public record AuthResult(String token, AccountView account) { }
}
