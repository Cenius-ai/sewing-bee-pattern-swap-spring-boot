package swap.sewingbee.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.FibreContent;
import swap.sewingbee.domain.ListingStatus;

import java.util.List;

public interface FabricBundleRepository extends JpaRepository<FabricBundle, Long> {

    /** Fibre + colour catalogue query; both filters are optional. */
    @Query("""
            select b from FabricBundle b join fetch b.owner o
            where b.status = :status
              and (:fibre is null or b.fibreContent = :fibre)
              and (:colour is null or lower(b.dominantColour) like :colour)
            order by b.createdAt desc
            """)
    List<FabricBundle> search(@Param("status") ListingStatus status,
                              @Param("fibre") FibreContent fibre,
                              @Param("colour") String colour,
                              Pageable pageable);

    List<FabricBundle> findByStatusOrderByCreatedAtDesc(ListingStatus status, Pageable pageable);

    @Query("select b from FabricBundle b join fetch b.owner o where b.owner.id = :ownerId order by b.createdAt desc")
    List<FabricBundle> findOwnedBy(@Param("ownerId") Long ownerId);

    @Query("select b from FabricBundle b join fetch b.owner o where b.id = :id")
    FabricBundle findWithOwner(@Param("id") Long id);

    long countByStatus(ListingStatus status);
}
