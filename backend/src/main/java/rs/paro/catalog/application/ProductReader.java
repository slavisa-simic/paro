package rs.paro.catalog.application;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProductReader {
    List<String> barcodes();

    ProductPage search(String query, int page, int size);

    Optional<ProductDetails> findByBarcode(String barcode);

    Optional<List<ProductPrice>> history(String barcode, LocalDate from, LocalDate to);
}
