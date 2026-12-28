package rs.paro.catalog.infrastructure.images;

import org.apache.commons.csv.CSVFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rs.paro.catalog.application.ImageStorage;
import rs.paro.catalog.application.ProductImage;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Component
public class ImageIndex {

    private final Map<String, String> urls = new HashMap<>();
    private final ImageStorage storage;

    ImageIndex(ImageStorage storage, @Value("${paro.images.index}") String index,
               @Value("${paro.images.local-index}") String localIndex) throws IOException {
        this.storage = storage;
        read(Path.of(index));
        read(Path.of(localIndex));
    }

    private void read(Path path) throws IOException {
        if (!Files.isRegularFile(path)) {
            return;
        }
        var format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';').setHeader().setSkipHeaderRecord(true).get();
        try (var rows = format.parse(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            for (var row : rows) {
                urls.put(row.get("barcode"), row.get("url"));
            }
        }
    }

    String url(String barcode) {
        return urls.get(barcode);
    }

    public ProductImage photo(String barcode) {
        if (storage.find(barcode).isEmpty()) {
            return null;
        }
        String path = "/images/" + barcode + ".webp";
        String url = urls.get(barcode);
        if (url == null || url.isBlank()) {
            return new ProductImage(path, "Lokalna fotografija", null);
        }
        var provider = ImageProvider.from(URI.create(url));
        return new ProductImage(path, provider.displayName(), provider.productUrl(barcode));
    }
}
