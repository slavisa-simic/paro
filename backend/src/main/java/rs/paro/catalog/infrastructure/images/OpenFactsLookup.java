package rs.paro.catalog.infrastructure.images;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
@Profile("images")
class OpenFactsLookup {

    private final ObjectMapper json;
    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(5)).build();

    OpenFactsLookup(ObjectMapper json) {
        this.json = json;
    }

    String findUrl(String barcode) throws IOException, InterruptedException {
        // Javni API dozvoljava 15 pojedinačnih upita u minutu.
        Thread.sleep(4100);
        String url = "https://world.openfoodfacts.org/api/v2/product/" + barcode
                + ".json?product_type=all&fields=image_front_url";
        var request = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "Paro/0.1 (https://github.com/slavisa-simic/paro)")
                .timeout(Duration.ofSeconds(12)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 404) {
            return "";
        }
        if (response.statusCode() != 200) {
            throw new IOException("Open Facts HTTP " + response.statusCode());
        }
        return json.readTree(response.body()).path("product").path("image_front_url").asText("");
    }
}
