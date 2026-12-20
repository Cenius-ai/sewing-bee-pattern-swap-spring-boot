package swap.sewingbee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import swap.sewingbee.domain.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
