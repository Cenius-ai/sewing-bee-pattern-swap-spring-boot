package swap.sewingbee.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import swap.sewingbee.domain.GarmentType;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Pattern;

import java.util.List;

public interface PatternRepository extends JpaRepository<Pattern, Long> {

    /**
     * Size-aware catalogue query: keeps patterns whose [sizeFrom, sizeTo] range
     * brackets the requested size, optionally narrowed by garment type and a
     * keyword over title/designer. Every parameter is optional.
     */
    @Query("""
            select p from Pattern p join fetch p.owner o
            where p.status = :status
              and (:size is null or (p.sizeFrom <= :size and p.sizeTo >= :size))
              and (:garmentType is null or p.garmentType = :garmentType)
              and (:keyword is null or lower(p.title) like :keyword or lower(p.designer) like :keyword)
            order by p.createdAt desc
            """)
    List<Pattern> search(@Param("status") ListingStatus status,
                         @Param("size") Integer size,
                         @Param("garmentType") GarmentType garmentType,
                         @Param("keyword") String keyword,
                         Pageable pageable);

    List<Pattern> findByStatusOrderByCreatedAtDesc(ListingStatus status, Pageable pageable);

    @Query("select p from Pattern p join fetch p.owner o where p.owner.id = :ownerId order by p.createdAt desc")
    List<Pattern> findOwnedBy(@Param("ownerId") Long ownerId);

    @Query("select p from Pattern p join fetch p.owner o where p.id = :id")
    Pattern findWithOwner(@Param("id") Long id);

    long countByStatus(ListingStatus status);
}
