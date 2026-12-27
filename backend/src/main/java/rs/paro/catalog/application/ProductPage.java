package rs.paro.catalog.application;

import java.util.List;

public record ProductPage(
        List<ProductDetails> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
