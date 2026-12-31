package rs.paro.user.presentation;

import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import rs.paro.catalog.application.ProductReader;
import rs.paro.user.application.Accounts;
import rs.paro.user.application.Favorites;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final Accounts accounts;
    private final Favorites favorites;
    private final ProductReader products;

    public FavoriteController(Accounts accounts, Favorites favorites, ProductReader products) {
        this.accounts = accounts;
        this.favorites = favorites;
        this.products = products;
    }

    @GetMapping
    public List<String> favorites(Principal user) {
        return favorites.barcodes(accounts.find(user.getName()).id());
    }

    @PutMapping("/{barcode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(Principal user, @PathVariable @Pattern(regexp = "[0-9]{13}") String barcode) {
        if (products.findByBarcode(barcode).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        favorites.add(accounts.find(user.getName()).id(), barcode);
    }

    @DeleteMapping("/{barcode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal user, @PathVariable @Pattern(regexp = "[0-9]{13}") String barcode) {
        favorites.remove(accounts.find(user.getName()).id(), barcode);
    }
}
