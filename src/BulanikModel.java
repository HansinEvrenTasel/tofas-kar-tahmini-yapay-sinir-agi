import net.sourceforge.jFuzzyLogic.FIS;
import net.sourceforge.jFuzzyLogic.FunctionBlock;
import net.sourceforge.jFuzzyLogic.defuzzifier.DefuzzifierContinuous;
import net.sourceforge.jFuzzyLogic.rule.Variable;

/**
 * 1. odevdeki Tofas bulanik modelini (tofas.fcl) jFuzzyLogic ile calistirir.
 * Girdiler: uretim (adet/yil), calisan (kisi), pazar (adet/yil)
 * Cikti   : kar (milyar TL), durulama yontemi MOM (FCL'de METHOD : MM)
 *
 * Not: Kullanilan jFuzzyLogic surumundeki DefuzzifierMeanMax sinifinda hata vardir:
 * maksimum noktalari toplamak yerine (toplam += x) son noktayi atar (toplam = x),
 * bu yuzden tepe bir duzluk oldugunda "en sagdaki maksimum / nokta sayisi" doner
 * (orn. 330.000; 9.000; 1.100.000 icin 9,64 yerine 0,05). Bu nedenle cikarim
 * jFuzzyLogic ile yapilir, MOM ortalamasi ise birlesik cikti kumesinden
 * (defuzzifier'in ayriklastirilmis degerleri) burada dogru olarak hesaplanir.
 */
public class BulanikModel {

    public static final String FCL_DOSYASI = "tofas.fcl";

    private final FunctionBlock fb;

    public BulanikModel() {
        FIS fis = FIS.load(FCL_DOSYASI, false);
        if (fis == null) {
            throw new IllegalStateException("FCL dosyasi yuklenemedi: " + FCL_DOSYASI);
        }
        fb = fis.getFunctionBlock(null);
    }

    public double kar(double uretim, double calisan, double pazar) {
        fb.setVariable("uretim", uretim);
        fb.setVariable("calisan", calisan);
        fb.setVariable("pazar", pazar);
        fb.evaluate();
        Variable kar = fb.getVariable("kar");
        if (kar.getDefuzzifier() instanceof DefuzzifierContinuous) {
            return mom((DefuzzifierContinuous) kar.getDefuzzifier());
        }
        return kar.getValue();
    }

    private static double mom(DefuzzifierContinuous d) {
        double[] mu = d.getValues();
        double enBuyuk = 0;
        for (double m : mu) enBuyuk = Math.max(enBuyuk, m);
        if (enBuyuk <= 0) return 0;
        double toplam = 0;
        int adet = 0;
        for (int i = 0; i < mu.length; i++) {
            if (mu[i] == enBuyuk) {
                toplam += d.getMin() + i * d.getStepSize();
                adet++;
            }
        }
        return toplam / adet;
    }
}
