package rs.paro.user.infrastructure;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.user.application.Favorites;

import java.util.List;

interface FavoriteRepository extends Repository<AccountEntity, Long>, Favorites {
    @Override
    @Query(value = "SELECT barcode FROM favorites WHERE owner_id = :ownerId ORDER BY barcode", nativeQuery = true)
    List<String> barcodes(long ownerId);

    @Override
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO favorites (owner_id, barcode) VALUES (:ownerId, :barcode)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    void add(long ownerId, String barcode);

    @Override
    @Transactional
    @Modifying
    @Query(value = "DELETE FROM favorites WHERE owner_id = :ownerId AND barcode = :barcode", nativeQuery = true)
    void remove(long ownerId, String barcode);
}
