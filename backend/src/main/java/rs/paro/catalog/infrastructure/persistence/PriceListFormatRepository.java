package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

interface PriceListFormatRepository extends JpaRepository<PriceListFormat, String> {

    @Query("select f.name from PriceListFormat f order by f.name")
    List<String> findAllNames();
}
