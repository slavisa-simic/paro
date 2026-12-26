import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Offline primer. Ulaz je standardizovana tabela sa po jednom cenom po formatu.
// Uzorci izvod.csv i cene.csv su filtrirani i prerađeni iz cenovnika preuzetih
// 31.12.2026. preko Portala otvorenih podataka Srbije (Srpska licenca za otvorene podatke).
// Maxi (Delhaize Serbia) – https://tsmdelhaizeserbia.delhaize.rs/PublicDoc/cene_proizvoda_Delhaize.csv
// Gomex doo – https://aswcene.gomex.rs/upload/cene_proizvoda_gomex.csv
// UNIVEREXPORT - L – https://ucloud.univerexport.rs/opendata/univer.csv
class Korpa {
    record Item(String barcode, String name, int quantity) {}
    static final List<Item> BASKET = List.of(
        new Item("8600043032574", "Plazma posna 300 g", 1),
        new Item("8606018311750", "Grand Gold Strong 200 g", 1),
        new Item("8601500122135", "Moja Kravica, čokoladno mleko 1 l", 1)
    );

    // Kada su indeksi isti, cela kupovina ide u jedan market.
    static BigDecimal total(List<String> lines, int first, int second, boolean showItems) {
        String[] stores = lines.getFirst().split(";");
        BigDecimal sum = BigDecimal.ZERO;
        for (Item item : BASKET) {
            String line = lines.stream()
                .filter(row -> row.startsWith(item.barcode() + ";"))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Nedostaje " + item.barcode()));
            String[] fields = line.split(";", -1);
            BigDecimal a = new BigDecimal(fields[first]);
            BigDecimal b = new BigDecimal(fields[second]);
            int shop = a.compareTo(b) <= 0 ? first : second;
            BigDecimal cost = a.min(b).multiply(BigDecimal.valueOf(item.quantity()));
            sum = sum.add(cost);
            if (showItems) {
                System.out.printf("%s x %d — %s — %s RSD%n", item.name(), item.quantity(), stores[shop], cost);
            }
        }
        return sum;
    }

    public static void main(String[] args) throws IOException {
        List<String> rows = Files.readAllLines(Path.of("demo", "cene.csv"));
        String[] stores = rows.getFirst().split(";");
        int best = 1;
        BigDecimal single = total(rows, 1, 1, false);
        System.out.println("Paro • uzorak 31.12.2026.");
        for (int i = 1; i < stores.length; i++) {
            BigDecimal cost = total(rows, i, i, false);
            System.out.println(stores[i] + " — " + cost + " RSD");
            if (cost.compareTo(single) < 0) {
                best = i;
                single = cost;
            }
        }
        int left = best, right = best;
        BigDecimal cheapest = single;
        for (int i = 1; i < stores.length; i++) {
            for (int j = i + 1; j < stores.length; j++) {
                BigDecimal cost = total(rows, i, j, false);
                if (cost.compareTo(cheapest) < 0) {
                    cheapest = cost;
                    left = i;
                    right = j;
                }
            }
        }
        System.out.println("\nNajpovoljnija kupovina u najviše dva marketa");
        total(rows, left, right, true);
        System.out.println("Ukupno " + cheapest + " RSD");
        System.out.println("Ušteda prema najboljem pojedinačnom marketu " + single.subtract(cheapest) + " RSD");
    }
}
