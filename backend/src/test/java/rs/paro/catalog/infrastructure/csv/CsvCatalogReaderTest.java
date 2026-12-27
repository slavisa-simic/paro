package rs.paro.catalog.infrastructure.csv;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import rs.paro.catalog.domain.CatalogEntry;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(OutputCaptureExtension.class)
class CsvCatalogReaderTest {

    private static final String HEADER = "KATEGORIJA;NAZIV KATEGORIJE;Naziv proizvoda;Robna marka;"
            + "Barkod proizvoda;Jedinica mere;Naziv trgovca - formata;Datum cenovnika;Redovna cena;"
            + "Cena po jedinici mere;Snižena cena;Datum početka sniženja;Datum kraja sniženja;Stopa PDV;VRSTA_CENOVNIKA";
    private static final String ROW = "2;Kafa;\"Kafa; pržena\";Brend;0000040338637;kg;Format S;31-12-2026;"
            + "89.99;449.95;;;;20;VAZECI_CENOVNIK";

    @TempDir
    Path directory;

    private final CsvCatalogReader reader = new CsvCatalogReader();

    @Test
    void readsBomQuotedFieldsAndLeadingZerosAndSkipsMonthlySnapshots() throws IOException {
        Path file = Files.write(directory.resolve("test.csv"), List.of(
                "\uFEFF" + HEADER, ROW, ROW.replace("VAZECI_CENOVNIK", "MESECNI_PRESEK")
        ));

        List<CatalogEntry> entries = reader.read(file);

        assertThat(entries).hasSize(1);
        CatalogEntry entry = entries.getFirst();
        assertThat(entry.barcode()).isEqualTo("0000040338637");
        assertThat(entry.productName()).isEqualTo("Kafa; pržena");
        assertThat(entry.price().on(entry.priceDate())).isEqualByComparingTo(new BigDecimal("89.99"));
    }

    @Test
    void logsBadRowsAndKeepsTheNextValidOne(CapturedOutput output) throws IOException {
        Path file = Files.write(directory.resolve("test.csv"), List.of(
                HEADER, "samo;dve", ROW.replace("31-12", "31-02"), ROW.replace("89.99", "abc"),
                ROW.replace("0000040338637", "123"), ROW
        ));

        assertThat(reader.read(file)).hasSize(1);
        assertThat(output.getAll()).contains("test.csv, red 2", "red 3", "red 4", "red 5",
                "broj kolona", "Neispravan datum", "Neispravan iznos", "Barkod");
    }

    @Test
    void duplicatePriceInTheSameFileIsAmbiguous() throws IOException {
        Path file = Files.write(directory.resolve("test.csv"), List.of(HEADER, ROW, ROW.replace("89.99", "90.00")));

        IOException error = assertThrows(IOException.class, () -> reader.read(file));

        assertThat(error).hasMessageContaining("red 3").hasMessageContaining("0000040338637");
    }

    @Test
    void wrongHeaderOrUnclosedQuoteRejectsTheFile() throws IOException {
        Path file = directory.resolve("test.csv");
        Files.write(file, List.of("pogrešno;zaglavlje", ROW));
        assertThrows(IOException.class, () -> reader.read(file));

        Files.write(file, List.of(HEADER, ROW, "2;Kafa;\"nepotpun red"));
        assertThrows(IOException.class, () -> reader.read(file));
    }
}
