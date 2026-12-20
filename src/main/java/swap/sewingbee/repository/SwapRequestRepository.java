package swap.sewingbee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;

import java.util.List;

public interface SwapRequestRepository extends JpaRepository<SwapRequest, Long> {

    @Query("""
            select r from SwapRequest r join fetch r.requester join fetch r.owner
            where r.owner.id = :ownerId
            order by case when r.status = swap.sewingbee.domain.RequestStatus.PENDING then 0 else 1 end,
                     r.createdAt desc
            """)
    List<SwapRequest> findIncoming(@Param("ownerId") Long ownerId);

    @Query("""
            select r from SwapRequest r join fetch r.requester join fetch r.owner
            where r.requester.id = :requesterId
            order by case when r.status = swap.sewingbee.domain.RequestStatus.PENDING then 0 else 1 end,
                     r.createdAt desc
            """)
    List<SwapRequest> findOutgoing(@Param("requesterId") Long requesterId);

    @Query("""
            select r from SwapRequest r join fetch r.requester join fetch r.owner
            where r.id = :id
            """)
    SwapRequest findWithMembers(@Param("id") Long id);

    @Query("""
            select r from SwapRequest r join fetch r.requester join fetch r.owner
            where r.listingType = :type and r.listingId = :listingId
            order by r.createdAt asc
            """)
    List<SwapRequest> findByListing(@Param("type") RequestType type, @Param("listingId") Long listingId);

    boolean existsByListingTypeAndListingIdAndRequesterIdAndStatus(RequestType type, Long listingId,
                                                                   Long requesterId, RequestStatus status);

    List<SwapRequest> findByListingTypeAndListingIdAndStatus(RequestType type, Long listingId, RequestStatus status);

}
