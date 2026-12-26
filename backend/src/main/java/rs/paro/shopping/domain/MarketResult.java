package rs.paro.shopping.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public record MarketResult(String market, Optional<BigDecimal> total, List<String> missingBarcodes) {

    public MarketResult {
        missingBarcodes = List.copyOf(missingBarcodes);
    }
}
