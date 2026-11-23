public class LongTermScheduler implements Runnable {
    private final SharedData data;
    private int lastBlockedId = -1;

    public LongTermScheduler(SharedData data) {
        this.data = data;
    }

    @Override
    public void run() {
        try {
            data.awaitLoading();
            int tick = -1;
            while (true) {
                tick = data.awaitNextTick(tick);
                PCB p;
                while ((p = data.admitNextJob()) != null) {
                    System.out.printf("[Time %d ms] Long-Term Scheduler: Process %d loaded into Ready Queue (%d MB), memory utilization: %.2f%%%n",
                            tick, p.getId(), p.getMemoryRequired(), data.getMemoryUtilization());
                }
                if (data.isJobQueueEmpty()) {
                    data.finishLongTerm();
                    break;
                }
                PCB blocked = data.peekNextJob();
                if (blocked != null && blocked.getId() != lastBlockedId) {
                    lastBlockedId = blocked.getId();
                    System.out.printf("[Time %d ms] Long-Term Scheduler: Process %d waiting for memory (needs %d MB, free %d MB)%n",
                            tick, blocked.getId(), blocked.getMemoryRequired(), data.getMemoryFree());
                }
                data.markLongTermDone(tick);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            data.finishLongTerm();
        }
    }
}
