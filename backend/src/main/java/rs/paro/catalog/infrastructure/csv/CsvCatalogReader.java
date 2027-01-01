package rs.paro.catalog.infrastructure.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import rs.paro.catalog.application.CatalogReader;
import rs.paro.catalog.domain.CatalogEntry;
import rs.paro.catalog.domain.PackagePrice;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class CsvCatalogReader implements CatalogReader {

    private static final Logger log = LoggerFactory.getLogger(CsvCatalogReader.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader()
            .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW)
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .get();
    private static final List<String> COLUMNS = List.of(
            "KATEGORIJA", "NAZIV KATEGORIJE", "Naziv proizvoda", "Robna marka", "Barkod proizvoda",
            "Jedinica mere", "Naziv trgovca - formata", "Datum cenovnika", "Redovna cena",
            "Cena po jedinici mere", "Snižena cena", "Datum početka sniženja", "Datum kraja sniženja",
            "Stopa PDV", "VRSTA_CENOVNIKA"
    );

    @Override
    public List<CatalogEntry> read(Path file) throws IOException {
        return read(file, null, Set.of());
    }

    List<CatalogEntry> read(Path file, String formatName, Set<String> barcodes) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            reader.mark(1);
            if (reader.read() != '\uFEFF') {
                reader.reset();
            }
            try (CSVParser parser = FORMAT.parse(reader)) {
                return readRows(parser, file, formatName, barcodes);
            }
        } catch (UncheckedIOException ex) {
            throw new IOException("Greška pri čitanju fajla " + file.getFileName(), ex.getCause());
        }
    }

    private List<CatalogEntry> readRows(CSVParser parser, Path file, String formatName,
                                        Set<String> barcodes) throws IOException {
        List<String> headers = parser.getHeaderNames();
        if (headers.size() != COLUMNS.size() || !headers.containsAll(COLUMNS)) {
            throw new IOException("Neispravno zaglavlje cenovnika u fajlu " + file.getFileName());
        }

        List<CatalogEntry> entries = new ArrayList<>();
        Set<PriceKey> seen = new HashSet<>();
        String source = formatName == null ? file.getFileName().toString() : formatName;
        for (CSVRecord row : parser) {
            long line = parser.getCurrentLineNumber();
            try {
                if (!row.isConsistent()) {
                    throw new IllegalArgumentException("Pogrešan broj kolona.");
                }
                if ("MESECNI_PRESEK".equals(row.get("VRSTA_CENOVNIKA"))) {
                    continue;
                }
                // Dnevna provera prati proizvode iz kataloga u jednom izabranom formatu.
                if (formatName != null && (!formatName.equals(row.get("Naziv trgovca - formata"))
                        || !barcodes.contains(row.get("Barkod proizvoda")))) {
                    continue;
                }
                CatalogEntry entry = parseEntry(row);
                PriceKey key = new PriceKey(entry.barcode(), entry.formatName(), entry.priceDate());
                if (!seen.add(key)) {
                    throw new IOException(source + ", red " + line + ". Dupla cena za barkod "
                            + entry.barcode() + " u formatu " + entry.formatName() + " na dan " + entry.priceDate() + ".");
                }
                entries.add(entry);
            } catch (IllegalArgumentException ex) {
                String barcode = row.isSet("Barkod proizvoda") ? row.get("Barkod proizvoda") : "";
                log.warn("{}, red {} preskočen, barkod {}. {}", source, line,
                        barcode.matches("[0-9]{13}") ? barcode : "?", ex.getMessage());
            }
        }
        return entries;
    }

    private record PriceKey(String barcode, String formatName, LocalDate priceDate) {
    }

    private CatalogEntry parseEntry(CSVRecord row) {
        if (!"VAZECI_CENOVNIK".equals(row.get("VRSTA_CENOVNIKA"))) {
            throw new IllegalArgumentException("Nepoznata vrsta cenovnika.");
        }
        PackagePrice price = new PackagePrice(
                amount(row, "Redovna cena"), amount(row, "Snižena cena"),
                date(row, "Datum početka sniženja"), date(row, "Datum kraja sniženja")
        );
        LocalDate priceDate = date(row, "Datum cenovnika");
        if (priceDate == null) {
            throw new IllegalArgumentException("Nedostaje datum cenovnika.");
        }
        return new CatalogEntry(
                row.get("Barkod proizvoda"), row.get("Naziv proizvoda"), row.get("Robna marka"),
                row.get("NAZIV KATEGORIJE"), row.get("Naziv trgovca - formata"), priceDate, price
        );
    }

    private BigDecimal amount(CSVRecord row, String column) {
        String value = row.get(column);
        if (value.isEmpty()) {
            return null;
        }
        if (!value.matches("-?[0-9]+(\\.[0-9]+)?")) {
            throw new IllegalArgumentException("Neispravan iznos u koloni „" + column + "“.");
        }
        return new BigDecimal(value);
    }

    private LocalDate date(CSVRecord row, String column) {
        String value = row.get(column);
        try {
            return value.isEmpty() ? null : LocalDate.parse(value, DATE);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Neispravan datum u koloni „" + column + "“.");
        }
    }
}
