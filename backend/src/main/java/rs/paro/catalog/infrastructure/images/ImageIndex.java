package rs.paro.catalog.infrastructure.images;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rs.paro.catalog.application.ImageStorage;
import rs.paro.catalog.application.ProductImage;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ImageIndex {

    private static final CSVFormat CSV = CSVFormat.DEFAULT.builder().setDelimiter(';').get();
    private final Map<String, String> urls = new ConcurrentHashMap<>();
    private final ImageStorage storage;
    private final Path localFile;

    ImageIndex(ImageStorage storage, @Value("${paro.images.index}") String index,
               @Value("${paro.images.local-index}") String localIndex) throws IOException {
        this.storage = storage;
        this.localFile = Path.of(localIndex);
        read(Path.of(index));
        read(localFile);
    }

    private void read(Path path) throws IOException {
        if (!Files.isRegularFile(path)) {
            return;
        }
        var format = CSV.builder().setHeader().setSkipHeaderRecord(true).get();
        try (var rows = format.parse(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            for (var row : rows) {
                urls.put(row.get("barcode"), row.get("url"));
            }
        }
    }

    String url(String barcode) {
        return urls.get(barcode);
    }

    void remember(String barcode, String url) throws IOException {
        Files.createDirectories(localFile.toAbsolutePath().getParent());
        try (var writer = Files.newBufferedWriter(localFile, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
             var csv = new CSVPrinter(writer, CSV)) {
            if (Files.size(localFile) == 0) {
                csv.printRecord("barcode", "url");
            }
            csv.printRecord(barcode, url);
        }
        urls.put(barcode, url);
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
        try {
            var provider = ImageProvider.from(URI.create(url));
            return new ProductImage(path, provider.displayName(), provider.productUrl(barcode));
        } catch (IllegalArgumentException e) {
            return new ProductImage(path, "Lokalna fotografija", null);
        }
    }
}
