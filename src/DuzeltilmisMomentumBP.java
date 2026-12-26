import java.util.IdentityHashMap;
import java.util.Map;

import org.neuroph.core.Connection;
import org.neuroph.core.Neuron;
import org.neuroph.core.Weight;
import org.neuroph.nnet.learning.MomentumBackpropagation;

/**
 * Neuroph 2.98'deki MomentumBackpropagation sinifinin momentum hatasini duzelten alt sinif.
 *
 * Kutuphanede onceki agirlik degisimi, weight.weightChange alanindan okunur; ancak bu alan
 * her ornekten sonra (applyWeightChanges) sifirlandigi icin cevrimici (online) egitimde
 * onceki degisim her zaman 0 olur ve momentum terimi hic etki etmez. Burada standart
 * momentumlu geri yayilim uygulanir:
 *
 *     dw(t) = -ogrenmeOrani * delta * girdi + momentum * dw(t-1)
 *
 * Onceki degisimler sinif icinde saklandigi icin learn() cagrilari arasinda da korunur
 * (epoch epoch elle egitimde momentum sifirlanmaz). Yalnizca cevrimici mod icindir.
 */
public class DuzeltilmisMomentumBP extends MomentumBackpropagation {

    private static final long serialVersionUID = 1L;

    private final transient Map<Weight, double[]> oncekiDegisim = new IdentityHashMap<>();

    @Override
    public void calculateWeightChanges(Neuron neuron) {
        double delta = neuron.getDelta();
        for (Connection baglanti : neuron.getInputConnections()) {
            Weight agirlik = baglanti.getWeight();
            double[] onceki = oncekiDegisim.computeIfAbsent(agirlik, k -> new double[1]);
            double degisim = -learningRate * delta * baglanti.getInput() + momentum * onceki[0];
            onceki[0] = degisim;
            agirlik.weightChange = degisim;
        }
    }
}
