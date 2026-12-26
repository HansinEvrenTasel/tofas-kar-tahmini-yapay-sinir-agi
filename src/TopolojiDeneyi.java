import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.neuroph.core.data.DataSet;
import org.neuroph.nnet.MultiLayerPerceptron;

/**
 * 10 farkli ag denemesi. Tum denemeler ayni rastgele %75-%25 ayrimi uzerinde,
 * momentumlu BP ile ayni epoch sayisinda egitilir; her epochtaki egitim ve test
 * MSE degerleri kaydedilir. En dusuk son test MSE'sini veren ag menude kullanilir
 * (Ag.EN_IYI).
 *
 * Ciktilar: sonuclar/topoloji_sonuclari.csv, sonuclar/epoch_hatalari.csv,
 *           sonuclar/epoch_hata_grafigi.png (10 egri ayni grafikte)
 */
public class TopolojiDeneyi {

    static final int EPOCH = 500;
    static final long TOHUM = 42;  

    static final Ag.Ayar[] DENEMELER = {
            new Ag.Ayar("D1",  new int[] { 4 },      0.2,  0.7, EPOCH),
            new Ag.Ayar("D2",  new int[] { 8 },      0.2,  0.7, EPOCH),
            new Ag.Ayar("D3",  new int[] { 16 },     0.2,  0.7, EPOCH),
            new Ag.Ayar("D4",  new int[] { 32 },     0.2,  0.7, EPOCH),
            new Ag.Ayar("D5",  new int[] { 8, 8 },   0.2,  0.7, EPOCH),
            new Ag.Ayar("D6",  new int[] { 16, 8 },  0.2,  0.7, EPOCH),
            new Ag.Ayar("D7",  new int[] { 16, 16 }, 0.2,  0.7, EPOCH),
            new Ag.Ayar("D8",  new int[] { 32, 16 }, 0.2,  0.7, EPOCH),
            new Ag.Ayar("D9",  new int[] { 16, 16 }, 0.05, 0.9, EPOCH),
            new Ag.Ayar("D10", new int[] { 16, 16 }, 0.5,  0.3, EPOCH),
    };

    public static void main(String[] args) throws IOException {
        List<double[]> veri = VeriSeti.oku();
        DataSet[] et = VeriSeti.egitimTestAyir(veri, 0.75, new Random(TOHUM));
        DataSet egitim = et[0], test = et[1];
        System.out.printf("Egitim: %d, Test: %d satir, her deneme %d epoch%n%n", egitim.size(), test.size(), EPOCH);

        int n = DENEMELER.length;
        double[][] egitimEgri = new double[n][EPOCH];
        double[][] testEgri = new double[n][EPOCH];
        double[] sure = new double[n];

        for (int d = 0; d < n; d++) {
            Ag.Ayar a = DENEMELER[d];
            MultiLayerPerceptron ag = Ag.olustur(a);
            ag.setLearningRule(Ag.kural(a, true, 1));   // her learn() = 1 epoch
            long t0 = System.currentTimeMillis();
            for (int e = 0; e < EPOCH; e++) {
                ag.learn(egitim);
                egitimEgri[d][e] = Ag.mse(ag, egitim);
                testEgri[d][e] = Ag.mse(ag, test);
            }
            sure[d] = (System.currentTimeMillis() - t0) / 1000.0;
            System.out.printf(Locale.US, "%-4s %-10s lr=%.2f m=%.2f  egitim MSE=%.6f  test MSE=%.6f  (%.1f sn)%n",
                    a.ad, a.topoloji(), a.ogrenmeOrani, a.momentum,
                    egitimEgri[d][EPOCH - 1], testEgri[d][EPOCH - 1], sure[d]);
        }

        new File("sonuclar").mkdirs();
        int enIyi = 0;
        try (PrintWriter pw = new PrintWriter("sonuclar/topoloji_sonuclari.csv", "UTF-8")) {
            pw.println("deneme,topoloji,ogrenme_orani,momentum,epoch,egitim_mse,test_mse,en_dusuk_test_mse,en_dusuk_test_epoch,sure_sn");
            for (int d = 0; d < n; d++) {
                Ag.Ayar a = DENEMELER[d];
                int minE = 0;
                for (int e = 1; e < EPOCH; e++) if (testEgri[d][e] < testEgri[d][minE]) minE = e;
                pw.printf(Locale.US, "%s,%s,%.2f,%.2f,%d,%.6f,%.6f,%.6f,%d,%.1f%n", a.ad, a.topoloji(), a.ogrenmeOrani,
                        a.momentum, EPOCH, egitimEgri[d][EPOCH - 1], testEgri[d][EPOCH - 1], testEgri[d][minE], minE + 1, sure[d]);
                if (testEgri[d][EPOCH - 1] < testEgri[enIyi][EPOCH - 1]) enIyi = d;
            }
        }
        try (PrintWriter pw = new PrintWriter("sonuclar/epoch_hatalari.csv", "UTF-8")) {
            StringBuilder b = new StringBuilder("epoch");
            for (Ag.Ayar a : DENEMELER) b.append(",").append(a.ad).append("_egitim,").append(a.ad).append("_test");
            pw.println(b);
            for (int e = 0; e < EPOCH; e++) {
                b = new StringBuilder(String.valueOf(e + 1));
                for (int d = 0; d < n; d++) {
                    b.append(String.format(Locale.US, ",%.6f,%.6f", egitimEgri[d][e], testEgri[d][e]));
                }
                pw.println(b);
            }
        }

        String[] adlar = new String[n];
        for (int d = 0; d < n; d++) adlar[d] = DENEMELER[d].ad + " (" + DENEMELER[d].topoloji() + ")";
        Grafik.ciz(adlar, egitimEgri, "Egitim MSE - Epoch (10 ag)", "sonuclar/epoch_hata_grafigi.png");
        Grafik.ciz(adlar, testEgri, "Test MSE - Epoch (10 ag)", "sonuclar/epoch_test_hata_grafigi.png");

        System.out.printf("%nEn iyi ag: %s (%s), test MSE = %.6f%n", DENEMELER[enIyi].ad,
                DENEMELER[enIyi].topoloji(), testEgri[enIyi][EPOCH - 1]);
        System.out.println("Sonuclar 'sonuclar' klasorune yazildi.");
    }
}
