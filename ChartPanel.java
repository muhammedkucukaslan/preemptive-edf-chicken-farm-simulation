import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.List;

/** 90 sn sonunda çizilen zaman/doygunluk çizgi grafiği (-%100 ... +%100). */
public class ChartPanel extends JPanel {
    static final Color[] COLORS = {
        new Color(31,119,180), new Color(255,127,14), new Color(44,160,44), new Color(214,39,40),
        new Color(148,103,189), new Color(140,86,75), new Color(227,119,194), new Color(127,127,127),
        new Color(188,189,34), new Color(23,190,207)};
    private final double[][] data;
    private final List<Chicken> chickens;

    public ChartPanel(double[][] data, List<Chicken> chickens) {
        this.data = data; this.chickens = chickens;
        setPreferredSize(new Dimension(1000, 600));
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw((Graphics2D) g, getWidth(), getHeight());
    }

    /** Başsız (headless) PNG üretimi için de kullanılır. */
    public void draw(Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE); g.fillRect(0, 0, w, h);
        int L = 70, R = 190, TOP = 50, B = 60;
        int pw = w - L - R, ph = h - TOP - B, n = data[0].length - 1;
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.setColor(Color.BLACK);
        g.drawString("Zaman / Doygunluk Grafiği (90 sn)", L, 30);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        for (int y = -100; y <= 100; y += 25) {              // Yatay ızgara + etiketler
            double py = TOP + ph * (100 - y) / 200.0;
            g.setColor(y == 0 ? Color.DARK_GRAY : new Color(225, 225, 225));
            g.draw(new Line2D.Double(L, py, L + pw, py));
            g.setColor(Color.BLACK);
            g.drawString((y > 0 ? "+" : "") + y + "%", L - 45, (float) py + 4);
        }
        for (int x = 0; x <= n; x += 10) {                   // Dikey ızgara
            double px = L + pw * x / (double) n;
            g.setColor(new Color(225, 225, 225));
            g.draw(new Line2D.Double(px, TOP, px, TOP + ph));
            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(x), (float) px - 6, TOP + ph + 18);
        }
        g.drawString("Zaman (sn)", L + pw / 2 - 30, h - 15);
        g.drawString("Doygunluk (%)", 5, TOP - 10);
        g.setStroke(new BasicStroke(1.8f));
        for (int i = 0; i < data.length; i++) {
            Path2D.Double p = new Path2D.Double();
            for (int t = 0; t <= n; t++) {
                double px = L + pw * t / (double) n, py = TOP + ph * (100 - data[i][t]) / 200.0;
                if (t == 0) p.moveTo(px, py); else p.lineTo(px, py);
            }
            g.setColor(COLORS[i % COLORS.length]);
            g.draw(p);
            Chicken c = chickens.get(i);                     // Gösterge
            g.fillRect(L + pw + 20, TOP + 20 * i, 14, 10);
            g.setColor(Color.BLACK);
            g.drawString("Tavuk " + i + " (C=" + c.C + ",T=" + c.T + ",S=" + c.S + ")",
                    L + pw + 40, TOP + 20 * i + 10);
        }
    }
}
