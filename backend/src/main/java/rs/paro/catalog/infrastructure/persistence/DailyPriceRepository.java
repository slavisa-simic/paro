package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

interface DailyPriceRepository extends JpaRepository<DailyPrice, DailyPriceId> {

    // Ako artikal nedostaje u poslednjem cenovniku formata, ne uzimamo staru cenu.
    @Query(value = """
            SELECT * FROM daily_prices
            WHERE barcode IN (:barcodes)
              AND (format_name, price_date) IN (
                  SELECT format_name, MAX(price_date)
                  FROM daily_prices
                  GROUP BY format_name
              )
            ORDER BY format_name, barcode
            """, nativeQuery = true)
    List<DailyPrice> findLatestPrices(@Param("barcodes") List<String> barcodes);
}
