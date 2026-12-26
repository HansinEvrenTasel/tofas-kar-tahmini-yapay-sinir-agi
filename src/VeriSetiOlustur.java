import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Random;

/**
 * 1. odevdeki bulanik modeli kullanarak 4000 satirlik veri setini uretir.
 * Girdiler, 1. odevdeki tanim araliklarinda duzgun dagilimli rastgele sayilardir;
 * her satirin cikti degeri (kar) bulanik modelin MOM ile durulanmis sonucudur.
 *
 * Calistirma: Eclipse'te bu sinifa sag tik > Run As > Java Application
 * Cikti     : veri/tofas_veri.csv  (ham degerler; normalizasyon programda yapilir)
 */
public class VeriSetiOlustur {

    public static final int SATIR_SAYISI = 4000;
    public static final long TOHUM = 2026;   

    public static void main(String[] args) throws IOException {
        BulanikModel model = new BulanikModel();
        Random r = new Random(TOHUM);

        new File("veri").mkdirs();
        try (PrintWriter pw = new PrintWriter(VeriSeti.DOSYA, "UTF-8")) {
            pw.println("uretim,calisan,pazar,kar");
            for (int i = 0; i < SATIR_SAYISI; i++) {
                double uretim  = Math.round(rastgele(r, VeriSeti.GIRDI_MIN[0], VeriSeti.GIRDI_MAX[0]));
                double calisan = Math.round(rastgele(r, VeriSeti.GIRDI_MIN[1], VeriSeti.GIRDI_MAX[1]));
                double pazar   = Math.round(rastgele(r, VeriSeti.GIRDI_MIN[2], VeriSeti.GIRDI_MAX[2]));
                double kar = model.kar(uretim, calisan, pazar);
                pw.printf(Locale.US, "%.0f,%.0f,%.0f,%.4f%n", uretim, calisan, pazar, kar);
            }
        }
        System.out.println(SATIR_SAYISI + " satirlik veri seti olusturuldu: " + VeriSeti.DOSYA);
    }

    private static double rastgele(Random r, double min, double max) {
        return min + r.nextDouble() * (max - min);
    }
}
