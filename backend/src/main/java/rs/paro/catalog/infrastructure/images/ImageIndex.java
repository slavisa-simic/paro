package rs.paro.catalog.infrastructure.images;

import org.apache.commons.csv.CSVFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Component
public class ImageIndex {

    private final Map<String, String> urls = new HashMap<>();

    ImageIndex(@Value("${paro.images.index}") Path index,
               @Value("${paro.images.local-index}") Path localIndex) throws IOException {
        read(index);
        read(localIndex);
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
}
