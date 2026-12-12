import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskSimulator {
    private static final int CLIENTS = 20;
    private static final int THREADS = 5;

    static class ClientTask implements Runnable {
        private final int id;
        private final AtomicInteger completed;
        private final Set<Integer> active;

        ClientTask(int id, AtomicInteger completed, Set<Integer> active) {
            this.id = id;
            this.completed = completed;
            this.active = active;
        }

        @Override
        public void run() {
            String worker = Thread.currentThread().getName();
            active.add(id);
            System.out.println(worker + " | client " + id + " STARTED | active: " + active);
            try {
                Thread.sleep(ThreadLocalRandom.current().nextInt(300, 1200));
                int done = completed.incrementAndGet();
                System.out.println(worker + " | client " + id + " COMPLETED | total: " + done);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(worker + " | client " + id + " INTERRUPTED");
            } finally {
                active.remove(id);
            }
        }
    }

    public static void main(String[] args) {
        AtomicInteger completed = new AtomicInteger();
        Set<Integer> active = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);

        for (int i = 1; i <= CLIENTS; i++) {
            pool.execute(new ClientTask(i, completed, active));
        }

        pool.shutdown();
        try {
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("Completed clients: " + completed.get() + "/" + CLIENTS);
        System.out.println("Active clients left: " + active.size());
    }
}
