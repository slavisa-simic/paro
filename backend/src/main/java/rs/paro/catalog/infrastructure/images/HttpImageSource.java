package rs.paro.catalog.infrastructure.images;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import rs.paro.catalog.application.ImageSource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

@Component
@Profile("images")
class HttpImageSource implements ImageSource {

    private final ImageIndex index;
    private final OpenFactsLookup lookup;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    HttpImageSource(ImageIndex index, OpenFactsLookup lookup) {
        this.index = index;
        this.lookup = lookup;
    }

    @Override
    public Optional<byte[]> download(String barcode) throws IOException, InterruptedException {
        String url = index.url(barcode);
        // Prazan red znači da smo već proverili barkod i da nema fotografije.
        if (url == null) {
            url = lookup.findUrl(barcode);
            if (!url.isBlank()) {
                ImageProvider.from(URI.create(url));
            }
            index.remember(barcode, url);
        }
        if (url.isBlank()) {
            return Optional.empty();
        }

        URI uri = URI.create(url);
        if (ImageProvider.from(uri) == ImageProvider.MAXI) {
            Thread.sleep(200);
        }
        var request = HttpRequest.newBuilder(uri)
                .header("User-Agent", "Paro/0.1 (https://github.com/slavisa-simic/paro)")
                .timeout(Duration.ofSeconds(12)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (var body = response.body()) {
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode());
            }
            int limit = 2 * 1024 * 1024;
            byte[] bytes = body.readNBytes(limit + 1);
            if (bytes.length > limit) {
                throw new IOException("Slika je veća od 2 MB.");
            }
            return Optional.of(bytes);
        }
    }
}
