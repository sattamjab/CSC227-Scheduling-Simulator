import java.util.ArrayList;

public class MediumTermScheduler implements Runnable {
    private SharedData data;

    public MediumTermScheduler(SharedData data) {
        this.data = data;
    }

    public void run() {
        try {
            data.waitForLoading();
            int time = -1;
            while (true) {
                time = data.waitMediumTermTurn(time);
                swapOut(time);
                swapIn(time);
                if (data.allFinished()) {
                    data.stopMediumTerm();
                    break;
                }
                data.mediumTermFinishedTime(time);
            }
        } catch (InterruptedException e) {
            data.stopMediumTerm();
        }
    }

    private void swapOut(int time) {
        while (data.getMemoryUtilization() > 90) {
            ArrayList<PCB> ready = data.getReadySnapshot();
            if (ready.isEmpty()) {
                return;
            }
            PCB victim = ready.get(0);
            for (PCB p : ready) {
                if (p.getMemoryRequired() > victim.getMemoryRequired()) {
                    victim = p;
                }
            }
            double before = data.getMemoryUtilization();
            if (!data.suspend(victim)) {
                return;
            }
            printIntervention(time, before, "Swap out", victim, "Ready", "Suspended");
        }
    }

    private void swapIn(int time) {
        if (data.getMemoryUtilization() >= 70) {
            return;
        }
        ArrayList<PCB> suspended = data.getSuspendSnapshot();
        for (PCB p : suspended) {
            double after = (data.getMemoryUsed() + p.getMemoryRequired()) * 100.0 / Memory.TOTAL;
            if (after <= 90) {
                double before = data.getMemoryUtilization();
                if (data.resume(p)) {
                    printIntervention(time, before, "Swap in", p, "Suspended", "Ready");
                }
                if (data.getMemoryUtilization() >= 70) {
                    return;
                }
            }
        }
    }

    private void printIntervention(int time, double before, String action, PCB p, String from, String to) {
        System.out.println("[Time " + time + " ms]");
        System.out.println("Medium-Term Scheduler Intervention");
        System.out.printf("Memory utilization: %.2f%%%n", before);
        System.out.println("Action: " + action + " Process " + p.getId());
        System.out.println("Process " + p.getId() + ": " + from + " -> " + to);
        System.out.printf("Memory utilization after intervention: %.2f%%%n", data.getMemoryUtilization());
        System.out.println();
    }
}
