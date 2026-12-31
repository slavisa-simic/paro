package rs.paro.catalog;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import rs.paro.catalog.application.ImportCatalog;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class CatalogImportTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");

    @Autowired
    ImportCatalog importer;

    @Autowired
    JdbcTemplate database;

    @Test
    void doesNotRepeatMigrationsAfterStartup(@Autowired Flyway flyway) {
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }

    @Test
    void importsDemoCatalogWithoutDuplicates() throws IOException {
        Path file = Path.of("..", "demo", "izvod.csv");
        LocalDate downloadedOn = LocalDate.of(2026, 12, 31);

        importer.importFile(file, downloadedOn);
        importer.importFile(file, downloadedOn);

        assertThat(database.queryForObject("SELECT count(*) FROM products", Integer.class)).isEqualTo(1207);
        assertThat(database.queryForObject("SELECT count(*) FROM price_list_formats", Integer.class)).isEqualTo(3);
        assertThat(database.queryForObject("SELECT count(*) FROM daily_prices", Integer.class)).isEqualTo(3621);

        // Cena kafe u Maxiju iz demo/cene.csv.
        BigDecimal coffeePrice = database.queryForObject("""
                SELECT package_price FROM daily_prices
                WHERE barcode = '8606018311750' AND format_name = 'Maxi'
                """, BigDecimal.class);
        assertThat(coffeePrice).isEqualByComparingTo("429.99");
    }
}
