package rs.paro.shopping.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class BasketCalculator {

    public BasketComparison compare(List<BasketItem> items, List<MarketPrices> markets) {
        if (items.isEmpty()) {
            return new BasketComparison(List.of());
        }

        List<MarketResult> results = new ArrayList<>();
        for (MarketPrices market : markets) {
            results.add(calculateForMarket(items, market));
        }
        return new BasketComparison(results);
    }

    private MarketResult calculateForMarket(List<BasketItem> items, MarketPrices prices) {
        BigDecimal sum = BigDecimal.ZERO;
        Set<String> missing = new LinkedHashSet<>();

        for (BasketItem item : items) {
            BigDecimal price = prices.pricesByBarcode().get(item.barcode());
            if (price == null) {
                missing.add(item.barcode());
                continue;
            }
            BigDecimal cost = price.multiply(BigDecimal.valueOf(item.quantity()));
            sum = sum.add(cost);
        }

        Optional<BigDecimal> total = missing.isEmpty() ? Optional.of(sum) : Optional.empty();
        return new MarketResult(prices.market(), total, List.copyOf(missing));
    }
}
