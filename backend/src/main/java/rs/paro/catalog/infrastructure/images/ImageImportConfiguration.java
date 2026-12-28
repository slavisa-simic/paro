package rs.paro.catalog.infrastructure.images;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import rs.paro.catalog.application.ImageSource;
import rs.paro.catalog.application.ImageStorage;
import rs.paro.catalog.application.ImportProductImages;
import rs.paro.catalog.application.ProductReader;

import java.io.IOException;

@Configuration(proxyBeanMethods = false)
@Profile("images")
class ImageImportConfiguration {

    private static final Logger log = LoggerFactory.getLogger(ImageImportConfiguration.class);

    @Bean
    @Order(2)
    ApplicationRunner importImages(ProductReader products, ImageSource source, ImageStorage storage) {
        var importer = new ImportProductImages(source, storage);
        return args -> {
            var barcodes = products.barcodes();
            int downloaded = 0;
            int failed = 0;
            for (String barcode : barcodes) {
                try {
                    if (importer.importIfMissing(barcode)) {
                        downloaded++;
                    }
                } catch (IOException | IllegalArgumentException e) {
                    failed++;
                    log.warn("Preskočena fotografija za {}. {}", barcode, e.getMessage());
                }
            }
            log.info("Uvoz slika završen. Proizvoda {}, novih slika {}, grešaka {}.",
                    barcodes.size(), downloaded, failed);
        };
    }
}
