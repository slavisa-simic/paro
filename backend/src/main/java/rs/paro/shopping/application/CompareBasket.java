package rs.paro.shopping.application;

import rs.paro.shopping.domain.BasketCalculator;
import rs.paro.shopping.domain.BasketComparison;
import rs.paro.shopping.domain.BasketItem;
import rs.paro.shopping.domain.MarketPrices;

import java.util.List;

public class CompareBasket {

    private final PriceReader prices;
    private final BasketCalculator calculator;

    public CompareBasket(PriceReader prices, BasketCalculator calculator) {
        this.prices = prices;
        this.calculator = calculator;
    }

    public BasketComparison compare(List<BasketItem> items) {
        List<String> barcodes = items.stream().map(BasketItem::barcode).distinct().toList();
        List<MarketPrices> markets = prices.findByBarcodes(barcodes);
        return calculator.compare(items, markets);
    }
}
