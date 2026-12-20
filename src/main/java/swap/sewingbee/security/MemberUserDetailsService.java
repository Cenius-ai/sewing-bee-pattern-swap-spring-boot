package swap.sewingbee.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import swap.sewingbee.repository.UserRepository;

/** Loads members by email address; the sign-in form field is named "username". */
@Service
public class MemberUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    public MemberUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return users.findByEmailIgnoreCase(email == null ? "" : email.trim())
                .map(MemberPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("No member with that email"));
    }
}
