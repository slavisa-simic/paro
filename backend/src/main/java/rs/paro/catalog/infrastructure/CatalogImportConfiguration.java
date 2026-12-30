package rs.paro.catalog.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import rs.paro.catalog.application.CatalogReader;
import rs.paro.catalog.application.CatalogStore;
import rs.paro.catalog.application.ImportCatalog;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

@Configuration(proxyBeanMethods = false)
class CatalogImportConfiguration {

    private static final Logger log = LoggerFactory.getLogger(CatalogImportConfiguration.class);

    @Bean
    Clock catalogClock() {
        return Clock.system(ZoneId.of("Europe/Belgrade"));
    }

    @Bean
    ImportCatalog importCatalog(CatalogReader reader, CatalogStore store) {
        return new ImportCatalog(reader, store);
    }

    @Bean
    @Order(1)
    @ConditionalOnProperty("paro.import.file")
    ApplicationRunner importPriceList(ImportCatalog importer,
                                      @Value("${paro.import.file}") String file,
                                      @Value("${paro.import.downloaded-on}") String downloadedOn) {
        return args -> {
            int count = importer.importFile(Path.of(file), LocalDate.parse(downloadedOn));
            log.info("Uvoz završen. Fajl {} preuzet je {}. Broj obrađenih cena je {}.", file, downloadedOn, count);
        };
    }
}
