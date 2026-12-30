package rs.paro.catalog.application;

import rs.paro.catalog.domain.CatalogEntry;

import java.time.LocalDate;
import java.util.List;

public interface PriceListStore {
    void savePrices(List<CatalogEntry> entries, String sourceFile, LocalDate downloadedOn);

    void recordFailure(String formatName, LocalDate checkedOn, String reason);

    List<PriceListStatus> statuses(LocalDate today);
}
