package rs.paro.catalog.application;

import rs.paro.catalog.domain.CatalogEntry;

import java.time.LocalDate;
import java.util.List;

public interface CatalogStore {
    void save(List<CatalogEntry> entries, String sourceFile, LocalDate downloadedOn);
}
