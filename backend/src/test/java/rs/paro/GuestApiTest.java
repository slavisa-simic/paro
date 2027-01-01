package rs.paro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import rs.paro.catalog.application.PriceListSource;
import rs.paro.catalog.application.PriceListStore;
import rs.paro.catalog.application.RefreshPriceList;
import rs.paro.catalog.domain.CatalogEntry;
import rs.paro.catalog.domain.PackagePrice;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("demo")
@AutoConfigureMockMvc
@Testcontainers
class GuestApiTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");

    @Autowired
    MockMvc api;

    @TestBean
    Clock catalogClock;

    static Clock catalogClock() {
        return Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneId.of("Europe/Belgrade"));
    }

    @Test
    void searchesProductsByName() throws Exception {
        api.perform(get("/api/products").param("q", "kafa").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].name").value(containsStringIgnoringCase("kafa")));
    }

    @Test
    void showsProductPricesByBarcode() throws Exception {
        api.perform(get("/api/products/8606018311750"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.barcode").value("8606018311750"))
                .andExpect(jsonPath("$.prices.length()").value(3));
    }

    @Test
    void showsRecordedPricesForTheLastWeek() throws Exception {
        api.perform(get("/api/products/8606018311750/history").param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("2026-12-26"))
                .andExpect(jsonPath("$.to").value("2027-01-01"))
                .andExpect(jsonPath("$.prices.length()").value(3))
                .andExpect(jsonPath("$.prices[1].formatName").value("Maxi"))
                .andExpect(jsonPath("$.prices[1].packagePrice").value(429.99));
    }

    @Test
    @Transactional
    void showsCoverageOfTheLatestPriceListWithoutReusingOldPrices(@Autowired PriceListStore lists) throws Exception {
        String barcode = "8606018311750";
        var price = new PackagePrice(new BigDecimal("425.00"), null, null, null);
        PriceListSource source = (url, format, barcodes) -> List.of(
                new CatalogEntry(barcode, "Kafa", "Grand", "Kafa", format, LocalDate.now(catalogClock), price));

        var update = new RefreshPriceList(source, lists, catalogClock);
        update.refresh("Maxi", URI.create("https://example.com/maxi.csv"), Set.of(barcode));

        api.perform(get("/api/price-lists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].formatName").value("Maxi"))
                .andExpect(jsonPath("$[1].priceCount").value(1))
                .andExpect(jsonPath("$[1].productCount").value(1207))
                .andExpect(jsonPath("$[1].lastCheckId").isNumber())
                .andExpect(jsonPath("$[1].lastSuccessfulCheck").value("2027-01-01"))
                .andExpect(jsonPath("$[1].stale").value(false));

        api.perform(get("/api/products/8601500122135"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prices.length()").value(2))
                .andExpect(jsonPath("$.prices[?(@.formatName == 'Maxi')]").isEmpty());
    }

    @Test
    void comparesTheDemoBasket() throws Exception {
        String basket = """
                {"items": [
                    {"barcode": "8600043032574", "quantity": 1},
                    {"barcode": "8606018311750", "quantity": 1},
                    {"barcode": "8601500122135", "quantity": 1}
                ]}
                """;

        api.perform(post("/api/baskets/compare").contentType(MediaType.APPLICATION_JSON).content(basket))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cheapestMarket").value("Maxi"))
                .andExpect(jsonPath("$.results[1].total").value(new BigDecimal("959.97")))
                .andExpect(jsonPath("$.bestPlan.total").value(897.97))
                .andExpect(jsonPath("$.bestPlan.savings").value(62.00))
                .andExpect(jsonPath("$.bestPlan.purchases[1].items[0].barcode").value("8601500122135"));
    }
}
