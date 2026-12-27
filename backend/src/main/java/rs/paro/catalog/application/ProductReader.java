package rs.paro.catalog.application;

import java.util.Optional;

public interface ProductReader {
    ProductPage search(String query, int page, int size);

    Optional<ProductDetails> findByBarcode(String barcode);
}
