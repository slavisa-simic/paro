package rs.paro.catalog.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.shopping.application.PriceReader;
import rs.paro.shopping.domain.MarketPrices;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
class JpaPriceReader implements PriceReader {

    private final PriceListFormatRepository formats;
    private final DailyPriceRepository prices;

    JpaPriceReader(PriceListFormatRepository formats, DailyPriceRepository prices) {
        this.formats = formats;
        this.prices = prices;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarketPrices> findByBarcodes(List<String> barcodes) {
        if (barcodes.isEmpty()) {
            return List.of();
        }

        // U poređenju ostaje i market koji nema cenu ni za jednu traženu stavku.
        Map<String, Map<String, BigDecimal>> byMarket = new LinkedHashMap<>();
        for (String market : formats.findAllNames()) {
            byMarket.put(market, new HashMap<>());
        }
        for (DailyPrice price : prices.findLatestPrices(barcodes)) {
            byMarket.get(price.formatName()).put(price.barcode(), price.packagePrice());
        }

        List<MarketPrices> markets = new ArrayList<>();
        byMarket.forEach((market, amounts) -> markets.add(new MarketPrices(market, amounts)));
        return markets;
    }
}
