package rs.paro.shopping.domain;

import java.math.BigDecimal;
import java.util.Map;

// Svaki format prodavnice ima svoj cenovnik sa cenama pakovanja.
public record MarketPrices(String market, Map<String, BigDecimal> pricesByBarcode) {

    public MarketPrices {
        pricesByBarcode = Map.copyOf(pricesByBarcode);
    }
}
