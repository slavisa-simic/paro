package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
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

    @Query("""
            select p from DailyPrice p
            where p.id.barcode = :barcode and p.id.priceDate between :fromDate and :toDate
            order by p.id.priceDate, p.id.formatName
            """)
    List<DailyPrice> findHistory(String barcode, LocalDate fromDate, LocalDate toDate);

    @Query(value = """
            SELECT * FROM daily_prices WHERE format_name = :formatName
            ORDER BY price_date DESC, downloaded_on DESC LIMIT 1
            """, nativeQuery = true)
    DailyPrice findLatestForFormat(String formatName);

    @Query("select count(p) from DailyPrice p where p.id.formatName = :formatName and p.id.priceDate = :priceDate")
    long countForFormat(String formatName, LocalDate priceDate);

    @Modifying
    @Query("delete from DailyPrice p where p.id.formatName = :formatName and p.id.priceDate = :priceDate")
    void deletePriceList(String formatName, LocalDate priceDate);
}
