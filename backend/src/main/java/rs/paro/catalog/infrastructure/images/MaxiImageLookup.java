package rs.paro.catalog.infrastructure.images;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

@Component
@Profile("images")
class MaxiImageLookup {

    private static final Logger log = LoggerFactory.getLogger(MaxiImageLookup.class);
    private static final URI SITEMAP = URI.create("https://www.maxi.rs/sitemap/delhaizesitemap-0.xml.gz");

    private final boolean enabled;
    private Map<String, String> photos;

    MaxiImageLookup(@Value("${paro.images.maxi:false}") boolean enabled) {
        this.enabled = enabled;
    }

    String findUrl(String productId) throws InterruptedException {
        if (!enabled || productId == null) {
            return null;
        }
        // Jedno preuzimanje za sve artikle kojima nedostaje slika.
        if (photos == null) {
            try {
                photos = readSitemap();
            } catch (IOException | SAXException | ParserConfigurationException e) {
                log.warn("Maxi katalog slika nije dostupan. {}", e.getMessage());
                photos = Map.of();
            }
        }
        return photos.get(productId);
    }

    private Map<String, String> readSitemap() throws IOException, InterruptedException,
            SAXException, ParserConfigurationException {
        var request = HttpRequest.newBuilder(SITEMAP)
                .header("User-Agent", "Paro/0.1 (https://github.com/slavisa-simic/paro)")
                .timeout(Duration.ofSeconds(25)).build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (var body = response.body()) {
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode());
            }
            try (var xml = new GZIPInputStream(body)) {
                return productPhotos(xml);
            }
        }
    }

    private Map<String, String> productPhotos(InputStream xml)
            throws ParserConfigurationException, IOException, SAXException {
        var factory = DocumentBuilderFactory.newDefaultInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var document = factory.newDocumentBuilder().parse(xml);
        var entries = document.getElementsByTagName("url");
        Map<String, String> result = new HashMap<>();
        for (int i = 0; i < entries.getLength(); i++) {
            var entry = (Element) entries.item(i);
            var page = entry.getElementsByTagName("loc").item(0);
            var photo = entry.getElementsByTagName("image:loc").item(0);
            if (page != null && photo != null && page.getTextContent().contains("/p/")) {
                String url = page.getTextContent();
                String productId = url.substring(url.lastIndexOf('/') + 1);
                result.put(productId, photo.getTextContent());
            }
        }
        return result;
    }
}
