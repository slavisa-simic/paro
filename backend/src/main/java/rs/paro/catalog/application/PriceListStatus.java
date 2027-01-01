package rs.paro.catalog.application;

import java.time.LocalDate;

public record PriceListStatus(
        String formatName,
        LocalDate priceDate,
        LocalDate downloadedOn,
        String sourceFile,
        long priceCount,
        long productCount,
        Long lastCheckId,
        LocalDate lastCheckedOn,
        LocalDate lastSuccessfulCheck,
        boolean failed,
        boolean stale
) {
}
