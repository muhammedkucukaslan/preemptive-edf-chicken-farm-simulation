import java.util.List;

/** Her saniye her tavuğun doygunluk yüzdesini kaydeder (grafik verisi). */
public class HistoryRecorder {
    public final double[][] data;   // [tavuk][saniye]

    public HistoryRecorder(int n, int duration) { data = new double[n][duration + 1]; }

    public void record(int t, List<Chicken> chickens) {
        for (Chicken c : chickens) data[c.id][t] = c.satiety();
    }
}
