package rs.paro.catalog.application;

import java.util.List;

public record ProductDetails(
        String barcode,
        String name,
        String brand,
        String category,
        ProductImage image,
        List<ProductPrice> prices
) {
}
