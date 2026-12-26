import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.neuroph.core.data.DataSet;
import org.neuroph.core.data.DataSetRow;

/**
 * Veri setinin okunmasi, normalizasyonu, rastgele %75-%25 ayrimi ve K-Fold parcalari.
 * Normalizasyon min-max yontemiyle [0, 1] araligina yapilir; sinirlar
 * 1. odevdeki degisken araliklaridir.
 */
public class VeriSeti {

    public static final String DOSYA = "veri/tofas_veri.csv";

    //                                     uretim   calisan  pazar
    public static final double[] GIRDI_MIN = {      0,  4608,   491947 };
    public static final double[] GIRDI_MAX = { 420000, 11120,  1413898 };
    public static final double KAR_MIN = -6.03;
    public static final double KAR_MAX = 23.64;


    public static List<double[]> oku() throws IOException {
        List<double[]> satirlar = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DOSYA))) {
            String satir = br.readLine(); 
            while ((satir = br.readLine()) != null) {
                if (satir.isBlank()) continue;
                String[] p = satir.split(",");
                satirlar.add(new double[] {
                        Double.parseDouble(p[0]), Double.parseDouble(p[1]),
                        Double.parseDouble(p[2]), Double.parseDouble(p[3]) });
            }
        }
        return satirlar;
    }

    public static double[] normalizeGirdi(double uretim, double calisan, double pazar) {
        double[] g = { uretim, calisan, pazar };
        double[] n = new double[3];
        for (int i = 0; i < 3; i++) {
            n[i] = (g[i] - GIRDI_MIN[i]) / (GIRDI_MAX[i] - GIRDI_MIN[i]);
        }
        return n;
    }

    public static double normalizeKar(double kar) {
        return (kar - KAR_MIN) / (KAR_MAX - KAR_MIN);
    }

    public static double denormalizeKar(double y) {
        return KAR_MIN + y * (KAR_MAX - KAR_MIN);
    }

    public static DataSet dataSetYap(List<double[]> satirlar) {
        DataSet ds = new DataSet(3, 1);
        for (double[] s : satirlar) {
            ds.add(new DataSetRow(normalizeGirdi(s[0], s[1], s[2]), new double[] { normalizeKar(s[3]) }));
        }
        return ds;
    }

    public static DataSet[] egitimTestAyir(List<double[]> tum, double egitimOrani, Random r) {
        List<double[]> karisik = new ArrayList<>(tum);
        Collections.shuffle(karisik, r);
        int n = (int) Math.round(karisik.size() * egitimOrani);
        return new DataSet[] {
                dataSetYap(karisik.subList(0, n)),
                dataSetYap(karisik.subList(n, karisik.size())) };
    }


    public static List<DataSet[]> kFold(List<double[]> tum, int k, Random r) {
        List<double[]> karisik = new ArrayList<>(tum);
        Collections.shuffle(karisik, r);
        int n = karisik.size();
        List<DataSet[]> katlar = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            int bas = i * n / k, son = (i + 1) * n / k;
            List<double[]> test = karisik.subList(bas, son);
            List<double[]> egitim = new ArrayList<>(karisik.subList(0, bas));
            egitim.addAll(karisik.subList(son, n));
            katlar.add(new DataSet[] { dataSetYap(egitim), dataSetYap(test) });
        }
        return katlar;
    }
}
