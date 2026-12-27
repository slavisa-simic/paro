package rs.paro.catalog.presentation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.paro.catalog.application.ProductDetails;
import rs.paro.catalog.application.ProductPage;
import rs.paro.catalog.application.ProductReader;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductReader products;

    public ProductController(ProductReader products) {
        this.products = products;
    }

    @GetMapping
    public ProductPage search(@RequestParam(defaultValue = "") String q,
                              @RequestParam(defaultValue = "0") @Min(0) int page,
                              @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return products.search(q.strip(), page, size);
    }

    @GetMapping("/{barcode}")
    public ResponseEntity<ProductDetails> findByBarcode(@PathVariable @Pattern(regexp = "[0-9]{13}") String barcode) {
        return ResponseEntity.of(products.findByBarcode(barcode));
    }
}
