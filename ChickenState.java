import java.awt.Color;

public enum ChickenState {
    EATING("YİYOR", new Color(80, 200, 120)),
    FULL("TOK", new Color(100, 170, 240)),
    HUNGRY("ACIKTI", new Color(255, 170, 60)),
    DEAD("ÖLÜ", new Color(150, 150, 150));

    public final String label;
    public final Color color;

    ChickenState(String label, Color color) {
        this.label = label;
        this.color = color;
    }
}
