import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class Grafik {

    static final Color[] RENKLER = {
            new Color(31, 119, 180), new Color(255, 127, 14), new Color(44, 160, 44), new Color(214, 39, 40),
            new Color(148, 103, 189), new Color(140, 86, 75), new Color(227, 119, 194), new Color(127, 127, 127),
            new Color(188, 189, 34), new Color(23, 190, 207) };

    public static void ciz(String[] adlar, double[][] egriler, String baslik, String dosya) throws IOException {
        int W = 1100, H = 650, sol = 90, sag = 250, ust = 50, alt = 70;
        int pw = W - sol - sag, ph = H - ust - alt;
        int epoch = egriler[0].length;

        double ymin = Double.MAX_VALUE, ymax = 0;
        for (double[] e : egriler) for (double v : e) { ymin = Math.min(ymin, v); ymax = Math.max(ymax, v); }
        double lmin = Math.floor(Math.log10(ymin)), lmax = Math.ceil(Math.log10(ymax));

        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (double l = lmin; l <= lmax; l++) {           // yatay izgara (10'un kuvvetleri)
            int y = ust + (int) (ph * (lmax - l) / (lmax - lmin));
            g.setColor(new Color(225, 225, 225));
            g.drawLine(sol, y, sol + pw, y);
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.format(Locale.US, "1e%d", (int) l), sol - 45, y + 4);
        }
        int adim = Math.max(1, epoch / 10);
        for (int e = 0; e <= epoch; e += adim) {           // x ekseni
            int x = sol + (int) ((double) pw * e / epoch);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(x, ust, x, ust + ph);
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.valueOf(e), x - 10, ust + ph + 18);
        }
        g.setColor(Color.BLACK);
        g.drawRect(sol, ust, pw, ph);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString(baslik, sol, 30);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString("Epoch", sol + pw / 2 - 20, H - 25);
        g.drawString("MSE (log)", 10, ust - 10);

        g.setStroke(new BasicStroke(1.8f));
        for (int d = 0; d < egriler.length; d++) {
            g.setColor(RENKLER[d % RENKLER.length]);
            int px = -1, py = -1;
            for (int e = 0; e < epoch; e++) {
                int x = sol + (int) ((double) pw * (e + 1) / epoch);
                int y = ust + (int) (ph * (lmax - Math.log10(egriler[d][e])) / (lmax - lmin));
                if (px >= 0) g.drawLine(px, py, x, y);
                px = x;
                py = y;
            }
            int ly = ust + 20 + d * 24;                     // lejant
            g.fillRect(sol + pw + 20, ly - 8, 22, 4);
            g.setColor(Color.BLACK);
            g.drawString(adlar[d], sol + pw + 50, ly);
        }
        g.dispose();
        ImageIO.write(img, "png", new File(dosya));

        if (!GraphicsEnvironment.isHeadless()) {
            JFrame f = new JFrame(baslik);
            f.add(new JLabel(new ImageIcon(img)));
            f.pack();
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.setVisible(true);
        }
    }
}
