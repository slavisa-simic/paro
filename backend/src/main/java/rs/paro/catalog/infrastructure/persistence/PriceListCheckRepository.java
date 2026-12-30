package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

interface PriceListCheckRepository extends JpaRepository<PriceListCheck, Long> {

    @Query(value = """
            SELECT name FROM price_list_formats
            UNION SELECT format_name FROM price_list_checks
            ORDER BY 1
            """, nativeQuery = true)
    List<String> findFormats();

    PriceListCheck findFirstByFormatNameOrderByIdDesc(String formatName);

    @Query("select max(c.checkedOn) from PriceListCheck c where c.formatName = :formatName and c.priceDate is not null")
    LocalDate lastSuccessfulCheck(String formatName);
}
