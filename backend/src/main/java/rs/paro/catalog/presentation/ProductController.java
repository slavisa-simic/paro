package rs.paro.catalog.presentation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import rs.paro.catalog.application.ProductDetails;
import rs.paro.catalog.application.ProductPage;
import rs.paro.catalog.application.ProductPrice;
import rs.paro.catalog.application.ProductReader;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductReader products;
    private final Clock clock;

    public ProductController(ProductReader products, Clock clock) {
        this.products = products;
        this.clock = clock;
    }

    @GetMapping
    public ProductPage search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Prva stranica ima broj 0.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Veličina stranice mora biti bar 1.")
            @Max(value = 100, message = "Najveća veličina stranice je 100.") int size) {
        return products.search(q.strip(), page, size);
    }

    @GetMapping("/{barcode}")
    public ResponseEntity<ProductDetails> findByBarcode(
            @PathVariable @Pattern(regexp = "[0-9]{13}", message = "Barkod mora imati 13 cifara.") String barcode) {
        return ResponseEntity.of(products.findByBarcode(barcode));
    }

    @GetMapping("/{barcode}/history")
    public ResponseEntity<PriceHistory> history(
            @PathVariable @Pattern(regexp = "[0-9]{13}", message = "Barkod mora imati 13 cifara.") String barcode,
            @RequestParam(defaultValue = "30")
            @Pattern(regexp = "7|30|90", message = "Izaberi period od 7, 30 ili 90 dana.") String days) {
        LocalDate today = LocalDate.now(clock);
        LocalDate from = today.minusDays(Integer.parseInt(days) - 1);
        return ResponseEntity.of(products.history(barcode, from, today)
                .map(prices -> new PriceHistory(from, today, prices)));
    }

    public record PriceHistory(LocalDate from, LocalDate to, List<ProductPrice> prices) {
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidParameter(HandlerMethodValidationException exception) {
        return Map.of("message", exception.getAllErrors().getFirst().getDefaultMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidPageNumber() {
        return Map.of("message", "Broj i veličina stranice moraju biti celi brojevi.");
    }
}
