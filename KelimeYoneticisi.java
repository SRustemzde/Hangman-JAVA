import java.io.*;
import java.util.*;

/**
 * Kelime listesini kategorilere göre yönetir.
 * kelimeler.txt içinde [KATEGORI] başlıkları desteklenir.
 */
public class KelimeYoneticisi {

    private final Map<String, List<String>> kategoriler  = new LinkedHashMap<>();
    private final List<String>              tumKelimeler = new ArrayList<>();
    private final Random                    rng          = new Random();

    public KelimeYoneticisi(String dosyaYolu) {
        yukle(dosyaYolu);
        if (tumKelimeler.isEmpty()) tumKelimeler.add("VARSAYILAN");
    }

    private void yukle(String yol) {
        String aktifKategori = "GENEL";
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(yol), "UTF-8"))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) continue;
                if (satir.startsWith("[") && satir.endsWith("]")) {
                    aktifKategori = satir.substring(1, satir.length() - 1);
                } else {
                    String kelime = satir.toUpperCase();
                    kategoriler.computeIfAbsent(aktifKategori, k -> new ArrayList<>()).add(kelime);
                    tumKelimeler.add(kelime);
                }
            }
        } catch (IOException ignored) {}
    }

    public String rastgeleKelime() {
        return tumKelimeler.get(rng.nextInt(tumKelimeler.size()));
    }

    public String rastgeleKelime(String kategori) {
        List<String> liste = kategoriler.getOrDefault(kategori, tumKelimeler);
        if (liste.isEmpty()) return rastgeleKelime();
        return liste.get(rng.nextInt(liste.size()));
    }

    public Set<String> getKategoriler() {
        return Collections.unmodifiableSet(kategoriler.keySet());
    }

    public boolean bosmu() {
        return tumKelimeler.isEmpty();
    }
}
