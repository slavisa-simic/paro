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
import java.util.Set;

@Component
@Profile("images")
class HttpImageSource implements ImageSource {

    private static final Set<String> HOSTS = Set.of(
            "openfoodfacts-images.s3.eu-west-3.amazonaws.com",
            "images.openfoodfacts.org", "images.openbeautyfacts.org",
            "images.openpetfoodfacts.org", "images.openproductsfacts.org",
            "static.maxi.rs"
    );

    private final ImageIndex index;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    HttpImageSource(ImageIndex index) {
        this.index = index;
    }

    @Override
    public Optional<byte[]> download(String barcode) throws IOException, InterruptedException {
        String url = index.url(barcode);
        if (url == null || url.isBlank()) {
            return Optional.empty();
        }

        URI uri = URI.create(url);
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null || !HOSTS.contains(uri.getHost())) {
            throw new IOException("Nepoznat izvor fotografije.");
        }
        if ("static.maxi.rs".equals(uri.getHost())) {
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
