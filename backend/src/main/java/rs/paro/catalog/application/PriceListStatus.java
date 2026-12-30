package rs.paro.catalog.application;

import java.time.LocalDate;

public record PriceListStatus(
        String formatName,
        LocalDate priceDate,
        LocalDate downloadedOn,
        String sourceFile,
        LocalDate lastCheckedOn,
        LocalDate lastSuccessfulCheck,
        boolean failed,
        boolean stale
) {
}
