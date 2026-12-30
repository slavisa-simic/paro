package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.catalog.application.ProductDetails;
import rs.paro.catalog.application.ProductPage;
import rs.paro.catalog.application.ProductPrice;
import rs.paro.catalog.application.ProductReader;
import rs.paro.catalog.infrastructure.images.ImageIndex;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
class JpaProductReader implements ProductReader {

    private final ProductRepository products;
    private final DailyPriceRepository prices;
    private final ImageIndex images;

    JpaProductReader(ProductRepository products, DailyPriceRepository prices, ImageIndex images) {
        this.products = products;
        this.prices = prices;
        this.images = images;
    }

    @Override
    public List<String> barcodes() {
        return products.barcodes();
    }

    @Override
    public ProductPage search(String query, int page, int size) {
        Page<Product> result = products.search(query, PageRequest.of(page, size));
        List<ProductDetails> items = withPrices(result.getContent());
        return new ProductPage(items, page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public Optional<ProductDetails> findByBarcode(String barcode) {
        return products.findById(barcode).map(product -> withPrices(List.of(product)).getFirst());
    }

    @Override
    public Optional<List<ProductPrice>> history(String barcode, LocalDate from, LocalDate to) {
        if (!products.existsById(barcode)) {
            return Optional.empty();
        }
        return Optional.of(prices.findHistory(barcode, from, to).stream()
                .map(DailyPrice::toProductPrice).toList());
    }

    private List<ProductDetails> withPrices(List<Product> items) {
        if (items.isEmpty()) {
            return List.of();
        }

        // Jedan upit za cene svih proizvoda sa stranice.
        List<String> barcodes = items.stream().map(Product::barcode).toList();
        Map<String, List<ProductPrice>> byBarcode = new HashMap<>();
        for (DailyPrice price : prices.findLatestPrices(barcodes)) {
            byBarcode.computeIfAbsent(price.barcode(), key -> new ArrayList<>()).add(price.toProductPrice());
        }

        List<ProductDetails> details = new ArrayList<>();
        for (Product product : items) {
            String barcode = product.barcode();
            details.add(product.toDetails(byBarcode.getOrDefault(barcode, List.of()), images.photo(barcode)));
        }
        return details;
    }
}
