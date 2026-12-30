package rs.paro.catalog.application;

import rs.paro.catalog.domain.CatalogEntry;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class RefreshPriceList {

    private final PriceListSource source;
    private final PriceListStore store;
    private final Clock clock;

    public RefreshPriceList(PriceListSource source, PriceListStore store, Clock clock) {
        this.source = source;
        this.store = store;
        this.clock = clock;
    }

    public int refresh(String format, URI url, Set<String> barcodes) throws IOException {
        try {
            List<CatalogEntry> entries = source.download(url, format, barcodes);
            LocalDate today = LocalDate.now(clock);
            if (entries.isEmpty()) {
                throw new IOException("Nema važećih cena za proizvode iz kataloga.");
            }
            LocalDate date = entries.getFirst().priceDate();
            if (date.isAfter(today)) {
                throw new IOException("Cenovnik je iz budućnosti.");
            }
            for (CatalogEntry entry : entries) {
                if (!date.equals(entry.priceDate()) || !format.equals(entry.formatName())) {
                    throw new IOException("Očekivan je jedan format i jedan datum cenovnika.");
                }
            }
            String file = Path.of(url.getPath()).getFileName().toString();
            store.savePrices(entries, file, today);
            return entries.size();
        } catch (IOException | RuntimeException ex) {
            // Neuspeh se čuva posle poništavanja transakcije sa cenama.
            store.recordFailure(format, LocalDate.now(clock), ex.getMessage());
            throw ex;
        }
    }
}
