import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Gerçek zamanlı izleme arayüzü: 10 panel (2x5) + üst bilgi çubuğu. */
public class MainFrame extends JFrame {
    private final List<ChickenPanel> panels = new ArrayList<>();
    private final JLabel info = new JLabel("", SwingConstants.CENTER);
    private boolean chartShown = false;

    public MainFrame(FeederMonitor monitor) {
        super("EDF Tavuk Çiftliği Simülasyonu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel grid = new JPanel(new GridLayout(2, 5, 6, 6));
        for (Chicken c : monitor.getChickens()) { ChickenPanel p = new ChickenPanel(c); panels.add(p); grid.add(p); }
        info.setFont(info.getFont().deriveFont(Font.BOLD, 16f));
        add(info, BorderLayout.NORTH); add(grid, BorderLayout.CENTER);
        setSize(1350, 700); setLocationRelativeTo(null);
        new javax.swing.Timer(100, e -> {                       // Akıcı güncelleme
            panels.forEach(ChickenPanel::refresh);
            info.setText("Süre: " + monitor.getNow() + " / 90 sn   |   Ölen: " + monitor.deaths
                    + "   |   Kesilme: " + monitor.preemptions);
            if (monitor.isEnded() && !chartShown) {              // 90 sn bitti: grafiği göster
                chartShown = true;
                JFrame f = new JFrame("Zaman / Doygunluk Grafiği");
                f.add(new ChartPanel(monitor.history().data, monitor.getChickens()));
                f.pack(); f.setVisible(true);
            }
        }).start();
    }
}
