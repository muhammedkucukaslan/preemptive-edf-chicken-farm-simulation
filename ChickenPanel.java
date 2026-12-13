import javax.swing.*;
import java.awt.*;

/** Tek bir tavuğun canlı durum paneli: durum etiketi + 3 ilerleme çubuğu. */
public class ChickenPanel extends JPanel {
    private final Chicken chicken;
    private final JLabel title = new JLabel(), stateLabel = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar eatBar = new JProgressBar(0, 100),
            fullBar = new JProgressBar(0, 100), hungerBar = new JProgressBar(0, 100);

    public ChickenPanel(Chicken c) {
        this.chicken = c;
        setLayout(new GridLayout(5, 1, 2, 2));
        setBorder(BorderFactory.createTitledBorder("Tavuk " + c.id + "  (C=" + c.C + " T=" + c.T + " S=" + c.S + ")"));
        stateLabel.setOpaque(true);
        stateLabel.setFont(stateLabel.getFont().deriveFont(Font.BOLD, 15f));
        for (JProgressBar b : new JProgressBar[]{eatBar, fullBar, hungerBar}) b.setStringPainted(true);
        add(stateLabel); add(eatBar); add(fullBar); add(hungerBar); add(title);
        refresh();
    }

    /** Swing zamanlayıcısı tarafından çağrılır (EDT üzerinde). */
    public void refresh() {
        ChickenState s = chicken.state;
        stateLabel.setText(s.label);
        setBackground(s.color); stateLabel.setBackground(s.color);
        eatBar.setValue(s == ChickenState.EATING ? 100 * chicken.eaten / chicken.C : 0);
        eatBar.setString("Yeme: " + (s == ChickenState.EATING ? chicken.eaten + "/" + chicken.C + " sn" : "-"));
        fullBar.setValue(s == ChickenState.FULL ? 100 * chicken.fullLeft / chicken.T : 0);
        fullBar.setString("Kalan tokluk: " + (s == ChickenState.FULL ? chicken.fullLeft + " sn" : "-"));
        int hv = s == ChickenState.DEAD ? 0 : 100 * chicken.hungerLeft / chicken.S;
        hungerBar.setValue(s == ChickenState.HUNGRY || s == ChickenState.EATING ? hv : (s == ChickenState.FULL ? 100 : 0));
        hungerBar.setString("Ölüm eşiği: " + (s == ChickenState.HUNGRY || s == ChickenState.EATING ? chicken.hungerLeft + " sn" : "-"));
        title.setText("");
    }
}
