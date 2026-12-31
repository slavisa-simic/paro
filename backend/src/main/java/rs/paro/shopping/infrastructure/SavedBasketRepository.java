package rs.paro.shopping.infrastructure;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

interface SavedBasketRepository extends JpaRepository<SavedBasketEntity, Long> {
    @EntityGraph(attributePaths = "items")
    List<SavedBasketEntity> findAllByOwnerIdOrderByIdDesc(long ownerId);

    Optional<SavedBasketEntity> findByOwnerIdAndId(long ownerId, long id);

    @Query(value = "SELECT count(*) FROM products WHERE barcode IN (:barcodes)", nativeQuery = true)
    int countProducts(List<String> barcodes);
}
