package swap.sewingbee.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.UserRepository;
import swap.sewingbee.web.form.RegisterForm;

import java.util.Locale;

@Service
public class MemberService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public MemberService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** True when the email already has an account (case-insensitive). */
    @Transactional(readOnly = true)
    public boolean emailTaken(String email) {
        return email != null && users.existsByEmailIgnoreCase(email.trim());
    }

    /**
     * Creates a member. The password is hashed here with the same encoder the
     * authentication provider verifies against.
     */
    @Transactional
    public User register(RegisterForm form) {
        String email = form.getEmail().trim().toLowerCase(Locale.UK);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("An account with that email already exists");
        }
        User user = new User(email, form.getDisplayName().trim(), passwordEncoder.encode(form.getPassword()),
                blankToNull(form.getCity()));
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public User require(Long id) {
        return users.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Signed-in member no longer exists"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Raised when an email is already registered. */
    public static class DuplicateEmailException extends RuntimeException {
        public DuplicateEmailException(String message) {
            super(message);
        }
    }
}
