package swap.sewingbee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import swap.sewingbee.domain.Meeting;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    List<Meeting> findAllByOrderByMeetingDateAsc();

    List<Meeting> findAllByOrderByMeetingDateDesc();

    Optional<Meeting> findFirstByMeetingDateGreaterThanEqualOrderByMeetingDateAsc(LocalDate date);

    Optional<Meeting> findFirstByOrderByMeetingDateDesc();
}
