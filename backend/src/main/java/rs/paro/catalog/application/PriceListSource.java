package rs.paro.catalog.application;

import rs.paro.catalog.domain.CatalogEntry;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Set;

public interface PriceListSource {
    List<CatalogEntry> download(URI url, String formatName, Set<String> barcodes) throws IOException;
}
