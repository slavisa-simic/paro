package rs.paro.shopping.infrastructure;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.shopping.application.SavedBasket;
import rs.paro.shopping.application.SavedBaskets;
import rs.paro.shopping.domain.BasketItem;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
class JpaSavedBaskets implements SavedBaskets {
    private final SavedBasketRepository baskets;

    JpaSavedBaskets(SavedBasketRepository baskets) {
        this.baskets = baskets;
    }

    @Override
    public List<SavedBasket> all(long ownerId) {
        return baskets.findAllByOwnerIdOrderByIdDesc(ownerId).stream().map(SavedBasketEntity::toBasket).toList();
    }

    @Override
    public Optional<SavedBasket> find(long ownerId, long id) {
        return baskets.findByOwnerIdAndId(ownerId, id).map(SavedBasketEntity::toBasket);
    }

    @Override
    public SavedBasket create(long ownerId, String name, List<BasketItem> items) {
        checkProducts(items);
        return baskets.save(new SavedBasketEntity(ownerId, name, items)).toBasket();
    }

    @Override
    public Optional<SavedBasket> update(long ownerId, long id, String name, List<BasketItem> items) {
        return baskets.findByOwnerIdAndId(ownerId, id).map(basket -> {
            checkProducts(items);
            basket.replace(name, items);
            return basket.toBasket();
        });
    }

    @Override
    public boolean delete(long ownerId, long id) {
        var basket = baskets.findByOwnerIdAndId(ownerId, id);
        basket.ifPresent(baskets::delete);
        return basket.isPresent();
    }

    private void checkProducts(List<BasketItem> items) {
        List<String> barcodes = items.stream().map(BasketItem::barcode).toList();
        if (baskets.countProducts(barcodes) != items.size()) {
            throw new IllegalArgumentException("Nepoznat ili ponovljen barkod.");
        }
    }
}
