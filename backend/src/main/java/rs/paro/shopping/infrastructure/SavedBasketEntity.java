package rs.paro.shopping.infrastructure;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import rs.paro.shopping.application.SavedBasket;
import rs.paro.shopping.domain.BasketItem;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "saved_baskets")
class SavedBasketEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long ownerId;
    private String name;

    @ElementCollection
    @CollectionTable(name = "saved_items", joinColumns = @JoinColumn(name = "basket_id"))
    @OrderColumn(name = "position")
    private List<Item> items = new ArrayList<>();

    @Embeddable
    record Item(String barcode, int quantity) {
    }

    protected SavedBasketEntity() {
    }

    SavedBasketEntity(long ownerId, String name, List<BasketItem> items) {
        this.ownerId = ownerId;
        replace(name, items);
    }

    void replace(String name, List<BasketItem> newItems) {
        this.name = name.strip();
        items.clear();
        for (BasketItem item : newItems) {
            items.add(new Item(item.barcode(), item.quantity()));
        }
    }

    SavedBasket toBasket() {
        return new SavedBasket(id, name, items.stream()
                .map(item -> new BasketItem(item.barcode(), item.quantity())).toList());
    }
}
