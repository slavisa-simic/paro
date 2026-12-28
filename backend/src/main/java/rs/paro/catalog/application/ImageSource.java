package rs.paro.catalog.application;

import java.io.IOException;
import java.util.Optional;

public interface ImageSource {

    Optional<byte[]> download(String barcode) throws IOException, InterruptedException;
}
