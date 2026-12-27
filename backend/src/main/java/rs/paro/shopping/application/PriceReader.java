package rs.paro.shopping.application;

import rs.paro.shopping.domain.MarketPrices;

import java.util.List;

public interface PriceReader {
    List<MarketPrices> findByBarcodes(List<String> barcodes);
}
