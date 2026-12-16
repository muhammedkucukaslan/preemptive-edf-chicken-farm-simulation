import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Kullanım: java Main [--modified | --hard] [--headless] [--tick=ms] [--out=grafik.png]
 *   --modified : Tavuk0 S=10, Tavuk2 S=11, Tavuk8 S=12 veri seti
 *   --hard     : zorlu (aşırı yüklü) demo veri seti
 *   --headless : GUI açmadan çalışır, sonuçları yazdırıp PNG üretir
 */
public class Main {
    static final int DURATION = 90;
    // {C, T, S}
    static final int[][] DATA = {
        /* Tavuk 0 */ {15,20,25},
        /* Tavuk 1 */ {4,15,6},
        /* Tavuk 2 */ {12,25,22},
        /* Tavuk 3 */ {5,12,7},
        /* Tavuk 4 */ {15,30,28},
        /* Tavuk 5 */ {6,18,8},
        /* Tavuk 6 */ {10,22,15},
        /* Tavuk 7 */ {3,10,4},
        /* Tavuk 8 */ {14,28,24},
        /* Tavuk 9 */ {7,19,10}};

    // {C, T, S} : toplam talep yemlik kapasitesinin yaklaşık 2 katı
    static final int[][] HARD = {
        {14,5,6}, {6,5,4}, {12,6,7}, {5,5,3}, {15,4,6},
        {7,6,4}, {10,4,3}, {4,4,3}, {12,5,5}, {7,5,4}};

    public static void main(String[] args) throws Exception {
        boolean modified = false, hard = false, headless = false; long tick = 1000; String out = "grafik.png";
        for (String a : args) {
            if (a.equals("--modified")) modified = true;
            else if (a.equals("--hard")) hard = true;
            else if (a.equals("--headless")) headless = true;
            else if (a.startsWith("--tick=")) tick = Long.parseLong(a.substring(7));
            else if (a.startsWith("--out=")) out = a.substring(6);
        }
        int[][] d = new int[DATA.length][];
        for (int i = 0; i < d.length; i++) d[i] = (hard ? HARD : DATA)[i].clone();
        if (modified && !hard) { d[0][2] = 10; d[2][2] = 11; d[8][2] = 12; }

        FeederMonitor m = new FeederMonitor(DURATION, d.length);
        for (int i = 0; i < d.length; i++) m.register(new Chicken(i, d[i][0], d[i][1], d[i][2], m));
        if (!headless) SwingUtilities.invokeLater(() -> new MainFrame(m).setVisible(true));
        m.getChickens().forEach(Thread::start);

        final long t = tick;
        Thread clock = new Thread(() -> m.runClock(t), "Saat");
        clock.start(); clock.join();

        ChartPanel cp = new ChartPanel(m.history().data, m.getChickens());   // PNG kaydı
        BufferedImage img = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
        cp.draw(img.createGraphics(), 1000, 600);
        ImageIO.write(img, "png", new File(out));

        System.out.println("\n=== ÖZET ===  Ölen: " + m.deaths + "  Kesilme: " + m.preemptions);
        for (Chicken c : m.getChickens())
            System.out.println("Tavuk " + c.id + ": " + (c.state == ChickenState.DEAD ? "ÖLDÜ" : "HAYATTA"));
        if (headless) System.exit(0);
    }
}