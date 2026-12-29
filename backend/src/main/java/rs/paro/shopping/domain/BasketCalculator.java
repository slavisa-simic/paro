package rs.paro.shopping.domain;

import rs.paro.shopping.domain.ShoppingPlan.PricedItem;
import rs.paro.shopping.domain.ShoppingPlan.Purchase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class BasketCalculator {

    public BasketComparison compare(List<BasketItem> items, List<MarketPrices> markets) {
        if (items.isEmpty()) {
            return new BasketComparison(List.of(), Optional.empty(), Optional.empty());
        }

        List<MarketResult> results = new ArrayList<>();
        for (MarketPrices market : markets) {
            results.add(calculateForMarket(items, market));
        }

        Optional<MarketResult> cheapest = results.stream()
                .filter(result -> result.missingBarcodes().isEmpty())
                .min(Comparator.comparing(result -> result.purchase().subtotal()));
        ShoppingPlan best = cheapest.map(result -> new ShoppingPlan(List.of(result.purchase()))).orElse(null);

        // Pri istom zbiru ostaje jedan odlazak, a među parovima prvi pronađeni par.
        for (int i = 0; i < markets.size(); i++) {
            for (int j = i + 1; j < markets.size(); j++) {
                ShoppingPlan pair = calculateForPair(items, markets.get(i), markets.get(j));
                if (pair != null && (best == null || pair.total().compareTo(best.total()) < 0)) {
                    best = pair;
                }
            }
        }
        return new BasketComparison(results, cheapest, Optional.ofNullable(best));
    }

    private MarketResult calculateForMarket(List<BasketItem> items, MarketPrices prices) {
        List<PricedItem> priced = new ArrayList<>();
        Set<String> missing = new LinkedHashSet<>();

        for (BasketItem item : items) {
            BigDecimal price = prices.pricesByBarcode().get(item.barcode());
            if (price == null) {
                missing.add(item.barcode());
                continue;
            }
            priced.add(new PricedItem(item, price));
        }

        return new MarketResult(new Purchase(prices.market(), priced), List.copyOf(missing));
    }

    private ShoppingPlan calculateForPair(List<BasketItem> items, MarketPrices first, MarketPrices second) {
        List<PricedItem> firstItems = new ArrayList<>();
        List<PricedItem> secondItems = new ArrayList<>();
        for (BasketItem item : items) {
            BigDecimal firstPrice = first.pricesByBarcode().get(item.barcode());
            BigDecimal secondPrice = second.pricesByBarcode().get(item.barcode());
            if (firstPrice == null && secondPrice == null) {
                return null;
            }
            if (secondPrice == null || (firstPrice != null && firstPrice.compareTo(secondPrice) <= 0)) {
                firstItems.add(new PricedItem(item, firstPrice));
            } else {
                secondItems.add(new PricedItem(item, secondPrice));
            }
        }
        return new ShoppingPlan(List.of(
                new Purchase(first.market(), firstItems),
                new Purchase(second.market(), secondItems)));
    }
}
