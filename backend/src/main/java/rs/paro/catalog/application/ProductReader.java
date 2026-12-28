package rs.paro.catalog.application;

import java.util.List;
import java.util.Optional;

public interface ProductReader {
    List<String> barcodes();

    ProductPage search(String query, int page, int size);

    Optional<ProductDetails> findByBarcode(String barcode);
}
