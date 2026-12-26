import org.neuroph.core.data.DataSet;
import org.neuroph.core.data.DataSetRow;
import org.neuroph.nnet.MultiLayerPerceptron;
import org.neuroph.nnet.learning.BackPropagation;
import org.neuroph.nnet.learning.MomentumBackpropagation;
import org.neuroph.util.TransferFunctionType;


public class Ag {

    public static class Ayar {
        public final String ad;
        public final int[] gizli;
        public final double ogrenmeOrani;
        public final double momentum;
        public final int epoch;

        public Ayar(String ad, int[] gizli, double ogrenmeOrani, double momentum, int epoch) {
            this.ad = ad;
            this.gizli = gizli;
            this.ogrenmeOrani = ogrenmeOrani;
            this.momentum = momentum;
            this.epoch = epoch;
        }

        public String topoloji() {
            StringBuilder sb = new StringBuilder("3");
            for (int g : gizli) sb.append("-").append(g);
            return sb.append("-1").toString();
        }
    }

    public static final Ayar EN_IYI = new Ayar("D7", new int[] { 16, 16 }, 0.2, 0.7, 500);

    public static MultiLayerPerceptron olustur(Ayar a) {
        int[] katmanlar = new int[a.gizli.length + 2];
        katmanlar[0] = 3;
        System.arraycopy(a.gizli, 0, katmanlar, 1, a.gizli.length);
        katmanlar[katmanlar.length - 1] = 1;
        return new MultiLayerPerceptron(TransferFunctionType.SIGMOID, katmanlar);
    }

    public static BackPropagation kural(Ayar a, boolean momentumlu, int epoch) {
        BackPropagation bp;
        if (momentumlu) {
            MomentumBackpropagation mbp = new DuzeltilmisMomentumBP();
            mbp.setMomentum(a.momentum);
            bp = mbp;
        } else {
            bp = new BackPropagation();
        }
        bp.setLearningRate(a.ogrenmeOrani);
        bp.setMaxIterations(epoch);
        bp.setMaxError(0.000001); 
        return bp;
    }

    public static void egit(MultiLayerPerceptron ag, DataSet egitim, Ayar a, boolean momentumlu) {
        ag.setLearningRule(kural(a, momentumlu, a.epoch));
        ag.learn(egitim);
    }

    public static double mse(MultiLayerPerceptron ag, DataSet ds) {
        double toplam = 0;
        for (DataSetRow satir : ds.getRows()) {
            ag.setInput(satir.getInput());
            ag.calculate();
            double hata = satir.getDesiredOutput()[0] - ag.getOutput()[0];
            toplam += hata * hata;
        }
        return toplam / ds.size();
    }

    public static double rmseMilyarTL(double mse) {
        return Math.sqrt(mse) * (VeriSeti.KAR_MAX - VeriSeti.KAR_MIN);
    }

    public static double tahmin(MultiLayerPerceptron ag, double uretim, double calisan, double pazar) {
        ag.setInput(VeriSeti.normalizeGirdi(uretim, calisan, pazar));
        ag.calculate();
        return VeriSeti.denormalizeKar(ag.getOutput()[0]);
    }
}
