package rs.paro.catalog.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.catalog.application.CatalogStore;
import rs.paro.catalog.domain.CatalogEntry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
class JpaCatalogStore implements CatalogStore {

    private final ProductRepository products;
    private final PriceListFormatRepository formats;
    private final DailyPriceRepository prices;

    JpaCatalogStore(ProductRepository products, PriceListFormatRepository formats, DailyPriceRepository prices) {
        this.products = products;
        this.formats = formats;
        this.prices = prices;
    }

    @Override
    @Transactional
    public void save(List<CatalogEntry> entries, String sourceFile, LocalDate downloadedOn) {
        Map<String, Product> uniqueProducts = new LinkedHashMap<>();
        Map<String, PriceListFormat> uniqueFormats = new LinkedHashMap<>();
        List<DailyPrice> dailyPrices = new ArrayList<>();

        for (CatalogEntry entry : entries) {
            // Trgovci mogu različito opisati isti proizvod. Koristimo prvi opis iz fajla.
            uniqueProducts.computeIfAbsent(entry.barcode(), barcode -> new Product(entry));
            uniqueFormats.computeIfAbsent(entry.formatName(), PriceListFormat::new);

            dailyPrices.add(new DailyPrice(entry, sourceFile, downloadedOn));
        }

        products.saveAll(uniqueProducts.values());
        formats.saveAll(uniqueFormats.values());
        prices.saveAll(dailyPrices);
    }
}
