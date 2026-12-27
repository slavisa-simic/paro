package rs.paro.catalog.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "price_list_formats")
class PriceListFormat {

    @Id
    private String name;

    protected PriceListFormat() {
    }

    PriceListFormat(String name) {
        this.name = name;
    }
}
