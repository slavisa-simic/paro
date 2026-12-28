package rs.paro.catalog.application;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

public interface ImageStorage {

    Optional<Path> find(String barcode);

    void save(String barcode, byte[] bytes) throws IOException;
}
