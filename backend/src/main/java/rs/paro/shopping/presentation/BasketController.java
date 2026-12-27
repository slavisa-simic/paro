package rs.paro.shopping.presentation;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rs.paro.shopping.application.CompareBasket;
import rs.paro.shopping.domain.BasketComparison;

import java.util.Map;

@RestController
@RequestMapping("/api/baskets")
public class BasketController {

    private final CompareBasket compareBasket;

    public BasketController(CompareBasket compareBasket) {
        this.compareBasket = compareBasket;
    }

    @PostMapping("/compare")
    public BasketResponse compare(@Valid @RequestBody BasketRequest request) {
        BasketComparison comparison = compareBasket.compare(request.toBasketItems());
        return BasketResponse.from(comparison);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidBasket() {
        return Map.of("message", "Za svaku stavku pošaljite samo barkod od 13 cifara i pozitivnu celobrojnu količinu.");
    }
}
