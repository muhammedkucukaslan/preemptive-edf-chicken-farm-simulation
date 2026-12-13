public class Chicken extends Thread {
    public final int id, C, T, S;
    private final FeederMonitor monitor;

    public volatile ChickenState state = ChickenState.FULL;
    public volatile int fullLeft;
    public volatile int hungerLeft;
    public volatile int eaten;
    public volatile int deadline;
    public volatile double startLevel;

    public Chicken(int id, int c, int t, int s, FeederMonitor monitor) {
        super("Tavuk-" + id);
        this.id = id; this.C = c; this.T = t; this.S = s;
        this.monitor = monitor;
        this.fullLeft = t;
        this.hungerLeft = s;
    }

    @Override
    public void run() {
        int seen = 0;
        try {
            while (true) {
                int now = monitor.awaitTick(seen);
                if (now < 0) return;
                seen = now;
                monitor.processTick(this, now);
                if (state == ChickenState.DEAD) return;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    void tick(int now, FeederMonitor m) {
        switch (state) {
            case FULL -> {
                if (--fullLeft <= 0) {
                    state = ChickenState.HUNGRY;
                    hungerLeft = S;
                    deadline = now + S;
                    m.waiting.add(this);
                    m.log(now, "Tavuk " + id + " acıktı (deadline=" + deadline + ")");
                }
            }
            case HUNGRY -> {
                if (--hungerLeft <= 0) {
                    state = ChickenState.DEAD;
                    m.waiting.remove(this);
                    m.deaths++;
                    m.log(now, "*** Tavuk " + id + " AÇLIKTAN ÖLDÜ ***");
                }
            }
            case EATING -> {
                if (++eaten >= C) {
                    m.eating.remove(this);
                    state = ChickenState.FULL;
                    fullLeft = T;
                    m.log(now, "Tavuk " + id + " tam doydu");
                } else if (--hungerLeft <= 0) {
                    m.eating.remove(this);
                    state = ChickenState.DEAD;
                    m.deaths++;
                    m.log(now, "*** Tavuk " + id + " YEMEK YERKEN AÇLIKTAN ÖLDÜ (" + eaten + "/" + C + ") ***");
                }
            }
            default -> { }
        }
    }

    public double satiety() {
        return switch (state) {
            case FULL -> 100.0 * fullLeft / T;
            case HUNGRY -> -100.0 * (S - hungerLeft) / S;
            case EATING -> startLevel + (100 - startLevel) * eaten / C;
            case DEAD -> -100.0;
        };
    }
}
