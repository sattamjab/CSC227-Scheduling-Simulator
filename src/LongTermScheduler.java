public class LongTermScheduler implements Runnable {
    private SharedData data;
    private int lastWaitingId = -1;

    public LongTermScheduler(SharedData data) {
        this.data = data;
    }

    public void run() {
        try {
            data.waitForLoading();
            int time = -1;
            while (true) {
                time = data.waitLongTermTurn(time);

                PCB p = data.loadNextJob();
                while (p != null) {
                    System.out.printf("[Time %d ms] Long-Term Scheduler: Process %d loaded into Ready Queue (%d MB), memory utilization: %.2f%%%n",
                            time, p.getId(), p.getMemoryRequired(), data.getMemoryUtilization());
                    p = data.loadNextJob();
                }

                if (data.isJobQueueEmpty()) {
                    data.stopLongTerm();
                    break;
                }

                PCB first = data.firstJob();
                if (first.getId() != lastWaitingId) {
                    lastWaitingId = first.getId();
                    System.out.printf("[Time %d ms] Long-Term Scheduler: Process %d waiting for memory (needs %d MB, free %d MB)%n",
                            time, first.getId(), first.getMemoryRequired(), data.getMemoryFree());
                }
                data.longTermFinishedTime(time);
            }
        } catch (InterruptedException e) {
            data.stopLongTerm();
        }
    }
}
