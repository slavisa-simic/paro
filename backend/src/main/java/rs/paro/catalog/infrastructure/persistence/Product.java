package rs.paro.catalog.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import rs.paro.catalog.application.ProductDetails;
import rs.paro.catalog.application.ProductImage;
import rs.paro.catalog.application.ProductPrice;
import rs.paro.catalog.domain.CatalogEntry;

import java.util.List;

@Entity
@Table(name = "products")
class Product {

    @Id
    private String barcode;
    private String name;
    private String brand;
    private String category;

    protected Product() {
    }

    Product(CatalogEntry entry) {
        barcode = entry.barcode();
        name = entry.productName();
        brand = entry.brand();
        category = entry.category();
    }

    String barcode() {
        return barcode;
    }

    ProductDetails toDetails(List<ProductPrice> prices, ProductImage image) {
        return new ProductDetails(barcode, name, brand, category, image, prices);
    }
}
