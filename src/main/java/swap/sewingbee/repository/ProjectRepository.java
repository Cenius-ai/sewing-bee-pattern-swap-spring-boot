package swap.sewingbee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import swap.sewingbee.domain.Project;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("""
            select p from Project p join fetch p.member join fetch p.meeting m
            where m.id = :meetingId
            order by p.createdAt asc
            """)
    List<Project> findByMeeting(@Param("meetingId") Long meetingId);

    @Query("""
            select p from Project p join fetch p.member join fetch p.meeting m
            where m.id = :meetingId and p.member.id = :memberId
            order by p.createdAt asc
            """)
    List<Project> findByMeetingAndMember(@Param("meetingId") Long meetingId, @Param("memberId") Long memberId);

    long countByMeetingId(Long meetingId);

    @Query("select p.meeting.id, count(p) from Project p group by p.meeting.id")
    List<Object[]> countGroupedByMeeting();

    @Query("""
            select p from Project p join fetch p.member join fetch p.meeting m
            where p.id = :id
            """)
    Project findWithMember(@Param("id") Long id);
}
