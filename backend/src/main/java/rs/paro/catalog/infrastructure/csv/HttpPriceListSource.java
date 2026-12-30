package rs.paro.catalog.infrastructure.csv;

import org.springframework.stereotype.Component;
import rs.paro.catalog.application.PriceListSource;
import rs.paro.catalog.domain.CatalogEntry;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPInputStream;

@Component
class HttpPriceListSource implements PriceListSource {

    private final CsvCatalogReader reader;

    HttpPriceListSource(CsvCatalogReader reader) {
        this.reader = reader;
    }

    @Override
    public List<CatalogEntry> download(URI url, String formatName, Set<String> barcodes) throws IOException {
        Path file = Files.createTempFile("paro-", ".csv");
        try {
            downloadFile(url, file);
            return reader.read(file, formatName, barcodes);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private void downloadFile(URI url, Path file) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.toURL().openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(60_000);
        connection.setRequestProperty("Accept-Encoding", "gzip");
        connection.setRequestProperty("User-Agent", "Paro/0.1 (https://github.com/slavisa-simic/paro)");
        try {
            int status = connection.getResponseCode();
            if (status != 200) {
                throw new IOException("HTTP " + status);
            }
            boolean gzip = "gzip".equalsIgnoreCase(connection.getContentEncoding());
            try (InputStream body = connection.getInputStream();
                 InputStream csv = gzip ? new GZIPInputStream(body) : body) {
                long bytes = Files.copy(csv, file, StandardCopyOption.REPLACE_EXISTING);
                long expected = connection.getContentLengthLong();
                if (!gzip && expected >= 0 && bytes != expected) {
                    throw new IOException("Preuzimanje cenovnika je prekinuto.");
                }
            }
        } finally {
            connection.disconnect();
        }
    }
}
