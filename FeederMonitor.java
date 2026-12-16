import java.util.*;
import java.util.concurrent.locks.*;

public class FeederMonitor {
    public static final int CAPACITY = 3;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition tickCond = lock.newCondition();
    private final Condition ackCond = lock.newCondition();

    final PriorityQueue<Chicken> waiting = new PriorityQueue<>(
            Comparator.<Chicken>comparingInt(c -> c.deadline).thenComparingInt(c -> c.id));
    final List<Chicken> eating = new ArrayList<>();

    private final List<Chicken> chickens = new ArrayList<>();
    private final HistoryRecorder recorder;
    private final int duration;
    private volatile int now = 0;
    private int pending = 0, alive = 0;
    private volatile boolean ended = false;
    public volatile int deaths = 0, preemptions = 0;   // GUI (EDT) kilitsiz okur
    public final List<String> events = Collections.synchronizedList(new ArrayList<>());

    public FeederMonitor(int duration, int n) {
        this.duration = duration;
        this.recorder = new HistoryRecorder(n, duration);
    }

    public void register(Chicken c) { chickens.add(c); alive++; }
    public HistoryRecorder history() { return recorder; }
    public boolean isEnded() { return ended; }
    public int getNow() { return now; }
    public List<Chicken> getChickens() { return chickens; }

    void log(int t, String msg) {
        String s = String.format("[t=%2d sn] %s", t, msg);
        events.add(s);
        System.out.println(s);
    }

    public int awaitTick(int seen) throws InterruptedException {
        lock.lock();
        try {
            while (now <= seen && !ended) tickCond.await();
            return ended ? -1 : now;
        } finally { lock.unlock(); }
    }

    public void processTick(Chicken c, int t) {
        lock.lock();
        try {
            c.tick(t, this);
            if (c.state == ChickenState.DEAD) alive--;
            if (--pending == 0) ackCond.signal();
        } finally { lock.unlock(); }
    }

    public void runClock(long tickMs) {
        recorder.record(0, chickens);
        try {
            while (true) {
                Thread.sleep(tickMs);
                lock.lock();
                try {
                    now++;
                    pending = alive;
                    if (alive > 0) {
                        tickCond.signalAll();
                        while (pending > 0) ackCond.await();
                    }
                    schedule();
                    recorder.record(now, chickens);
                    if (now >= duration) { ended = true; tickCond.signalAll(); return; }
                } finally { lock.unlock(); }
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void schedule() {
        while (!waiting.isEmpty()) {
            Chicken head = waiting.peek();
            if (eating.size() < CAPACITY) {
                waiting.poll();
                seat(head);
            } else {
                Chicken victim = Collections.max(eating, Comparator.comparingInt(c -> c.deadline));
                if (victim.deadline > head.deadline) {
                    preempt(victim);
                    waiting.poll();
                    seat(head);
                } else break;
            }
        }
    }

    private void seat(Chicken c) {
        c.state = ChickenState.EATING;
        c.eaten = 0;
        c.startLevel = -100.0 * (c.S - c.hungerLeft) / c.S;
        eating.add(c);
        log(now, "Tavuk " + c.id + " yemliğe alındı (deadline=" + c.deadline + ")");
    }

    private void preempt(Chicken v) {
        eating.remove(v);
        v.state = ChickenState.FULL;
        v.fullLeft = Math.max(1, Math.round((float) v.T * v.eaten / v.C));
        preemptions++;
        log(now, "Tavuk " + v.id + " KOVULDU (yediği: " + v.eaten + "/" + v.C
                + " sn, yeni tokluk=" + v.fullLeft + " sn)");
    }
}