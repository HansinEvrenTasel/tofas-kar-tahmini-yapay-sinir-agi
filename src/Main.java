import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

import org.neuroph.core.data.DataSet;
import org.neuroph.nnet.MultiLayerPerceptron;

public class Main {

    static final Locale TR = Locale.forLanguageTag("tr-TR");
    static final Random RASTGELE = new Random();
    static Scanner sc = new Scanner(System.in);
    static List<double[]> veri;

    public static void main(String[] args) throws IOException {
        veri = VeriSeti.oku();
        Ag.Ayar a = Ag.EN_IYI;
        System.out.println("=== Tofas Net Kar Tahmini - Yapay Sinir Agi ===");
        System.out.printf(TR, "Veri seti: %d satir | Ag: %s | Ogrenme orani: %.2f | Momentum: %.2f | Epoch: %d%n",
                veri.size(), a.topoloji(), a.ogrenmeOrani, a.momentum, a.epoch);

        while (true) {
            System.out.println();
            System.out.println("1- Agi Egit ve Test Et (Momentumlu)");
            System.out.println("2- Agi Egit ve Test Et (Momentumsuz)");
            System.out.println("3- Agi Egit Epoch Goster");
            System.out.println("4- Agi Egit ve Tekli Test (Momentumlu)");
            System.out.println("5- K-Fold Test");
            System.out.println("0- Cikis");
            int secim = tamsayiOku("Seciminiz: ", 0, 5);
            switch (secim) {
                case 1: egitVeTest(true); break;
                case 2: egitVeTest(false); break;
                case 3: epochGoster(); break;
                case 4: tekliTest(); break;
                case 5: kFold(); break;
                default:
                    System.out.println("Cikis yapildi.");
                    return;
            }
        }
    }

    // ---------------------------------------------------------------- 1 ve 2
    static void egitVeTest(boolean momentumlu) {
        DataSet[] et = VeriSeti.egitimTestAyir(veri, 0.75, RASTGELE);
        System.out.printf(TR, "Egitim: %d satir, Test: %d satir (rastgele secildi)%n", et[0].size(), et[1].size());
        System.out.println((momentumlu ? "Momentumlu" : "Momentumsuz") + " BP ile egitiliyor...");

        MultiLayerPerceptron ag = Ag.olustur(Ag.EN_IYI);
        long t0 = System.currentTimeMillis();
        Ag.egit(ag, et[0], Ag.EN_IYI, momentumlu);
        long sure = System.currentTimeMillis() - t0;

        double egitimMse = Ag.mse(ag, et[0]);
        double testMse = Ag.mse(ag, et[1]);
        System.out.printf(TR, "Egitim suresi       : %.1f sn%n", sure / 1000.0);
        System.out.printf(TR, "Egitim hatasi (MSE) : %.6f   (RMSE = %.3f milyar TL)%n", egitimMse, Ag.rmseMilyarTL(egitimMse));
        System.out.printf(TR, "Test hatasi   (MSE) : %.6f   (RMSE = %.3f milyar TL)%n", testMse, Ag.rmseMilyarTL(testMse));
    }

    // ---------------------------------------------------------------- 3
    static void epochGoster() {
        boolean momentumlu = evetHayir("Momentum kullanilsin mi? (E/H): ");
        int epochSayisi = tamsayiOku("Epoch sayisi (ornek " + Ag.EN_IYI.epoch + "): ", 1, 100000);
        DataSet[] et = VeriSeti.egitimTestAyir(veri, 0.75, RASTGELE);

        MultiLayerPerceptron ag = Ag.olustur(Ag.EN_IYI);
        // Her learn() cagrisi tek bir epoch calistirir; agirliklar cagrilar arasinda korunur.
        ag.setLearningRule(Ag.kural(Ag.EN_IYI, momentumlu, 1));

        System.out.println(" Epoch | Egitim MSE | Test MSE");
        System.out.println("-------+------------+-----------");
        for (int e = 1; e <= epochSayisi; e++) {
            ag.learn(et[0]);
            System.out.printf(TR, "%6d | %10.6f | %9.6f%n", e, Ag.mse(ag, et[0]), Ag.mse(ag, et[1]));
        }
    }

    // ---------------------------------------------------------------- 4
    static void tekliTest() {
        DataSet[] et = VeriSeti.egitimTestAyir(veri, 0.75, RASTGELE);
        System.out.println("Momentumlu BP ile egitiliyor...");
        MultiLayerPerceptron ag = Ag.olustur(Ag.EN_IYI);
        Ag.egit(ag, et[0], Ag.EN_IYI, true);
        System.out.printf(TR, "Egitim tamamlandi. Test MSE: %.6f%n", Ag.mse(ag, et[1]));

        BulanikModel bulanik = null;
        try {
            bulanik = new BulanikModel();
        } catch (Throwable t) {
            System.out.println("(Bulanik model yuklenemedi, yalnizca YSA sonucu gosterilecek.)");
        }

        do {
            double uretim  = sayiOku("Yillik uretim (adet, 0 - 420.000): ");
            double calisan = sayiOku("Ortalama calisan (kisi, 4.608 - 11.120): ");
            double pazar   = sayiOku("Turkiye otomotiv pazari (adet/yil, 491.947 - 1.413.898): ");
            double ysa = Ag.tahmin(ag, uretim, calisan, pazar);
            System.out.printf(TR, "YSA tahmini net kar          : %.2f milyar TL%n", ysa);
            if (bulanik != null) {
                double bm = bulanik.kar(uretim, calisan, pazar);
                System.out.printf(TR, "Bulanik model (1. odev, MOM) : %.2f milyar TL  (fark %.2f)%n", bm, ysa - bm);
            }
        } while (evetHayir("Baska bir girdi denensin mi? (E/H): "));
    }

    // ---------------------------------------------------------------- 5
    static void kFold() {
        int k = tamsayiOku("k degeri (2 - 20): ", 2, 20);
        List<DataSet[]> katlar = VeriSeti.kFold(veri, k, RASTGELE);
        double toplamEgitim = 0, toplamTest = 0;
        System.out.println(" Kat | Egitim MSE | Test MSE");
        System.out.println("-----+------------+-----------");
        for (int i = 0; i < k; i++) {
            DataSet egitim = katlar.get(i)[0], test = katlar.get(i)[1];
            MultiLayerPerceptron ag = Ag.olustur(Ag.EN_IYI);
            Ag.egit(ag, egitim, Ag.EN_IYI, true);
            double e = Ag.mse(ag, egitim), t = Ag.mse(ag, test);
            toplamEgitim += e;
            toplamTest += t;
            System.out.printf(TR, "%4d | %10.6f | %9.6f%n", i + 1, e, t);
        }
        System.out.println("-----+------------+-----------");
        System.out.printf(TR, "Ortalama egitim hatasi (MSE): %.6f%n", toplamEgitim / k);
        System.out.printf(TR, "Ortalama test hatasi   (MSE): %.6f%n", toplamTest / k);
    }

    // ---------------------------------------------------------------- yardimcilar
    static int tamsayiOku(String mesaj, int min, int max) {
        while (true) {
            System.out.print(mesaj);
            String s = sc.nextLine().trim();
            try {
                int d = Integer.parseInt(s);
                if (d >= min && d <= max) return d;
            } catch (NumberFormatException ignored) {
            }
            System.out.println(min + " ile " + max + " arasinda bir tamsayi girin.");
        }
    }

    static double sayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String s = sc.nextLine().trim().replace(".", "").replace(",", "");
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Lutfen gecerli bir sayi girin.");
            }
        }
    }

    static boolean evetHayir(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String s = sc.nextLine().trim().toUpperCase(TR);
            if (s.startsWith("E")) return true;
            if (s.startsWith("H")) return false;
        }
    }
}
