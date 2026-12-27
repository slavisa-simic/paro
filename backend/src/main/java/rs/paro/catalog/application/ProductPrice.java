package rs.paro.catalog.application;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductPrice(
        String formatName,
        BigDecimal regularPrice,
        BigDecimal packagePrice,
        LocalDate priceDate,
        LocalDate downloadedOn,
        String sourceFile
) {
}
