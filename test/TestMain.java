import java.util.List;

public class TestMain {
    public static void main(String[] args) throws InterruptedException {
        String file = args.length > 0 ? args[0] : "job.txt";
        SharedData data = new SharedData();
        Thread t1 = new Thread(new JobReader(file, data), "Thread-1");
        Thread t2 = new Thread(new LongTermScheduler(data), "Thread-2");
        t1.start();
        t2.start();
        PCB running = null;
        int maxUsed = 0;
        while (true) {
            data.syncLongTerm();
            maxUsed = Math.max(maxUsed, data.getMemoryUsed());
            if (data.allFinished()) {
                break;
            }
            if (running == null) {
                List<PCB> ready = data.getReadySnapshot();
                if (!ready.isEmpty()) {
                    running = ready.get(0);
                    data.dispatch(running);
                }
            }
            if (running != null) {
                running.setRemainingTime(running.getRemainingTime() - 1);
            }
            data.advanceClock();
            if (running != null && running.getRemainingTime() == 0) {
                data.terminate(running);
                running = null;
            }
        }
        t1.join();
        t2.join();
        for (PCB p : data.getTerminated()) {
            System.out.println("P" + p.getId() + " start=" + p.getStartTime() + " end=" + p.getTerminationTime()
                    + " wait=" + p.getWaitingTime() + " tat=" + p.getTurnaroundTime() + " readyAt=" + p.getReadyEntryTime());
        }
        System.out.println("max memory used=" + maxUsed + " MB, final used=" + data.getMemoryUsed());
    }
}
