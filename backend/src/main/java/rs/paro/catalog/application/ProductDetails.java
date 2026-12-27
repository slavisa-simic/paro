package rs.paro.catalog.application;

import java.util.List;

public record ProductDetails(
        String barcode,
        String name,
        String brand,
        String category,
        List<ProductPrice> prices
) {
}
