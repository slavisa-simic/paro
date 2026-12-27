package rs.paro.catalog;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import rs.paro.catalog.application.ImportCatalog;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Testcontainers
class CatalogImportTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6")
            .withDatabaseName("paro_test");

    private static final Path DEMO = Path.of("..", "demo");
    private static final LocalDate PRICE_DATE = LocalDate.of(2026, 12, 31);

    @Autowired
    ImportCatalog importer;

    @Autowired
    JdbcTemplate database;

    @TempDir
    Path directory;

    private String header;
    private String firstRow;

    @BeforeEach
    void prepareSample() throws IOException {
        assertThat(database.queryForObject("SELECT current_database()", String.class)).isEqualTo("paro_test");
        database.execute("TRUNCATE daily_prices, products, price_list_formats");
        try (var reader = Files.newBufferedReader(DEMO.resolve("izvod.csv"))) {
            header = reader.readLine();
            firstRow = reader.readLine();
        }
    }

    @Test
    void matchesEveryControlPriceBeforeAndAfterRepeatedImport() throws IOException {
        for (int run = 1; run <= 2; run++) {
            assertThat(importer.importFile(DEMO.resolve("izvod.csv"), PRICE_DATE)).isEqualTo(3621);

            assertThat(count("SELECT count(*) FROM products")).isEqualTo(1207);
            assertThat(count("SELECT count(*) FROM price_list_formats")).isEqualTo(3);
            assertThat(count("SELECT count(*) FROM daily_prices")).isEqualTo(3621);
            verifyControlPrices();
        }
    }

    private record Key(String barcode, String format) {
    }

    private void verifyControlPrices() throws IOException {
        Map<Key, BigDecimal> prices = new HashMap<>();
        database.query("SELECT barcode, format_name, package_price FROM daily_prices WHERE price_date = ?", row -> {
            Key key = new Key(row.getString("barcode"), row.getString("format_name"));
            prices.put(key, row.getBigDecimal("package_price"));
        }, PRICE_DATE);

        CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setHeader().get();
        try (var reader = Files.newBufferedReader(DEMO.resolve("cene.csv"));
             CSVParser control = format.parse(reader)) {
            List<String> headers = control.getHeaderNames();
            List<String> markets = headers.subList(1, headers.size());
            for (CSVRecord row : control) {
                for (String market : markets) {
                    Key key = new Key(row.get("barkod"), market);
                    assertThat(prices.remove(key)).as("%s", key)
                            .isEqualByComparingTo(new BigDecimal(row.get(market)));
                }
            }
        }
        assertThat(prices).isEmpty();
    }

    @Test
    void correctsOnePriceWithoutOverwritingAnotherFormatOrDate() throws IOException {
        Path file = directory.resolve("test.csv");
        String otherFormat = firstRow.replace("Maxi", "Maxi Online");
        String otherDate = firstRow.replace("31-12-2026", "30-12-2026");
        Files.write(file, List.of(header, firstRow, "pogrešan;red", otherFormat, otherDate));
        assertThat(importer.importFile(file, PRICE_DATE)).isEqualTo(3);

        Files.write(file, List.of(header, firstRow.replaceFirst("319[.]99", "300.00")));
        importer.importFile(file, PRICE_DATE.plusDays(1));

        assertThat(count("SELECT count(*) FROM daily_prices")).isEqualTo(3);
        assertThat(count("SELECT count(*) FROM daily_prices WHERE package_price = 319.99")).isEqualTo(2);
        assertThat(count("""
                SELECT count(*) FROM daily_prices WHERE format_name = 'Maxi' AND package_price = 300.00
                AND price_date = DATE '2026-12-31' AND downloaded_on = DATE '2027-01-01'
                AND source_file = 'test.csv'
                """)).isEqualTo(1);
    }

    @Test
    void keepsLastSuccessfulImportWhenFileIsBrokenOrHasNoValidRows() throws IOException {
        Path file = directory.resolve("sample.csv");
        Files.write(file, List.of(header, firstRow));
        importer.importFile(file, PRICE_DATE);

        Files.write(file, List.of(header, firstRow.replace("319.99", "1.00"), "2;\"nedovršeno"));
        assertThrows(IOException.class, () -> importer.importFile(file, PRICE_DATE));
        Files.write(file, List.of(header, "neispravan;red"));
        assertThrows(IllegalArgumentException.class, () -> importer.importFile(file, PRICE_DATE));

        assertThat(count("SELECT count(*) FROM daily_prices WHERE package_price = 319.99")).isEqualTo(1);
    }

    @Test
    void rollsBackAllTablesWhenDatabaseRejectsAPrice() throws IOException {
        Path original = Files.write(directory.resolve("original.csv"), List.of(header, firstRow));
        importer.importFile(original, PRICE_DATE);

        // Simuliramo grešku u poslednjoj tabeli, posle upisa novih proizvoda i formata.
        database.execute("ALTER TABLE daily_prices ADD CONSTRAINT reject_import CHECK (source_file <> 'blocked.csv')");
        try {
            String newProduct = firstRow.replace("8600043032574", "0000000000001").replace("Maxi", "Maxi Online");
            Path blocked = Files.write(directory.resolve("blocked.csv"),
                    List.of(header, firstRow.replace("319.99", "1.00"), newProduct));
            assertThrows(DataIntegrityViolationException.class, () -> importer.importFile(blocked, PRICE_DATE));
        } finally {
            database.execute("ALTER TABLE daily_prices DROP CONSTRAINT reject_import");
        }

        assertThat(count("SELECT count(*) FROM products")).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM price_list_formats")).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM daily_prices")).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM daily_prices WHERE package_price = 319.99")).isEqualTo(1);
    }

    private int count(String sql) {
        return database.queryForObject(sql, Integer.class);
    }
}
