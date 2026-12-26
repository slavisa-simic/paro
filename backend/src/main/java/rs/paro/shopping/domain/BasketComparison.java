package rs.paro.shopping.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record BasketComparison(List<MarketResult> results) {

    public BasketComparison {
        results = List.copyOf(results);
    }

    public Optional<MarketResult> cheapestMarket() {
        // Pri jednakim iznosima zadržavamo prvi market iz ulazne liste.
        return results.stream()
                .filter(result -> result.total().isPresent())
                .min(Comparator.comparing(result -> result.total().orElseThrow()));
    }
}
