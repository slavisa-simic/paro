package rs.paro.catalog.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.catalog.application.PriceListStatus;
import rs.paro.catalog.application.PriceListStore;
import rs.paro.catalog.domain.CatalogEntry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
class JpaPriceListStore implements PriceListStore {

    private final DailyPriceRepository prices;
    private final PriceListCheckRepository checks;
    private final PriceListFormatRepository formats;

    JpaPriceListStore(DailyPriceRepository prices, PriceListCheckRepository checks, PriceListFormatRepository formats) {
        this.prices = prices;
        this.checks = checks;
        this.formats = formats;
    }

    @Override
    @Transactional
    public void savePrices(List<CatalogEntry> entries, String sourceFile, LocalDate downloadedOn) {
        String format = entries.getFirst().formatName();
        LocalDate date = entries.getFirst().priceDate();
        formats.save(new PriceListFormat(format));
        // Kod ispravke istog dana izostavljena cena više ne važi.
        prices.deletePriceList(format, date);
        prices.saveAll(entries.stream().map(entry -> new DailyPrice(entry, sourceFile, downloadedOn)).toList());
        checks.save(new PriceListCheck(format, downloadedOn, date, null));
    }

    @Override
    public void recordFailure(String formatName, LocalDate checkedOn, String reason) {
        checks.save(new PriceListCheck(formatName, checkedOn, null, reason));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceListStatus> statuses(LocalDate today) {
        List<PriceListStatus> result = new ArrayList<>();
        for (String format : checks.findFormats()) {
            DailyPrice latest = prices.findLatestForFormat(format);
            var price = latest == null ? null : latest.toProductPrice();
            PriceListCheck check = checks.findFirstByFormatNameOrderByIdDesc(format);
            result.add(new PriceListStatus(format,
                    price == null ? null : price.priceDate(),
                    price == null ? null : price.downloadedOn(),
                    price == null ? null : price.sourceFile(),
                    check == null ? null : check.checkedOn(),
                    checks.lastSuccessfulCheck(format),
                    check != null && check.failed(),
                    price != null && price.priceDate().isBefore(today)));
        }
        return result;
    }
}
