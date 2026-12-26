package rs.paro.catalog.application;

import rs.paro.catalog.domain.CatalogEntry;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface CatalogReader {
    List<CatalogEntry> read(Path file) throws IOException;
}
