package rs.paro.catalog.application;

import rs.paro.catalog.domain.CatalogEntry;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class ImportCatalog {

    private final CatalogReader reader;
    private final CatalogStore store;

    public ImportCatalog(CatalogReader reader, CatalogStore store) {
        this.reader = reader;
        this.store = store;
    }

    public int importFile(Path file, LocalDate downloadedOn) throws IOException {
        if (downloadedOn == null) {
            throw new IllegalArgumentException("Datum preuzimanja je obavezan.");
        }

        // Pročitaj ceo fajl pre početka transakcije.
        List<CatalogEntry> entries = reader.read(file);
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("Fajl ne sadrži nijednu ispravnu dnevnu cenu.");
        }
        store.save(entries, file.getFileName().toString(), downloadedOn);
        return entries.size();
    }
}
