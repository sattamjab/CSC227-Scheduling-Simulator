import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static final int SJF = 1;
    static final int RR = 2;
    static final int PRIORITY = 3;
    static final int QUANTUM = 5;

    static SharedData data;
    static int algorithm;
    static boolean mediumEnabled;
    static Scanner in = new Scanner(System.in);

    static ArrayList<String> ganttNames = new ArrayList<>();
    static ArrayList<Integer> ganttStarts = new ArrayList<>();
    static ArrayList<Integer> ganttEnds = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        String file = "job.txt";
        if (args.length > 0) {
            file = args[0];
        }

        algorithm = askAlgorithm();
        mediumEnabled = askMediumTerm();

        data = new SharedData();
        Thread t1 = new Thread(new JobReader(file, data));
        Thread t2 = new Thread(new LongTermScheduler(data));
        Thread t3 = new Thread(new MediumTermScheduler(data));
        t1.start();
        t2.start();
        if (mediumEnabled) {
            t3.start();
        } else {
            data.stopMediumTerm();
        }

        runSimulation();

        t1.join();
        t2.join();
        if (mediumEnabled) {
            t3.join();
        }

        printGantt();
        printTable();
        if (algorithm == PRIORITY) {
            printStarved();
        }
    }

    static boolean askMediumTerm() {
        while (true) {
            System.out.print("Enable the medium-term scheduler? (y/n): ");
            String line = in.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("Invalid choice, try again.");
        }
    }

    static int askAlgorithm() {
        int choice = 0;
        while (choice < 1 || choice > 3) {
            System.out.println("Choose the CPU scheduling algorithm:");
            System.out.println("1. Shortest Job First (SJF)");
            System.out.println("2. Round Robin (q = 5 ms)");
            System.out.println("3. Priority (non-preemptive, with aging)");
            System.out.print("Your choice: ");
            String line = in.nextLine().trim();
            if (line.equals("1")) {
                choice = 1;
            } else if (line.equals("2")) {
                choice = 2;
            } else if (line.equals("3")) {
                choice = 3;
            } else {
                System.out.println("Invalid choice, try again.");
            }
        }
        return choice;
    }

    static void runSimulation() throws InterruptedException {
        PCB running = null;
        int quantumUsed = 0;

        while (true) {
            data.runLongTerm();
            data.runMediumTerm();
            if (data.allFinished()) {
                break;
            }
            int now = data.getClock();

            if (algorithm == PRIORITY) {
                checkStarvation(now);
            }

            if (running == null) {
                running = chooseNext();
                if (running != null) {
                    data.dispatch(running);
                    quantumUsed = 0;
                    startGantt("P" + running.getId(), now);
                    System.out.println("[Time " + now + " ms] Process " + running.getId() + " is running");
                } else {
                    startGantt("IDLE", now);
                }
            }

            if (running != null) {
                running.setRemainingTime(running.getRemainingTime() - 1);
                quantumUsed++;
            }
            data.advanceClock();
            int time = data.getClock();

            if (running != null && running.getRemainingTime() == 0) {
                data.terminate(running);
                endGantt(time);
                System.out.println("[Time " + time + " ms] Process " + running.getId() + " finished");
                running = null;
            } else if (running != null && algorithm == RR && quantumUsed == QUANTUM) {
                data.addToReady(running);
                endGantt(time);
                System.out.println("[Time " + time + " ms] Process " + running.getId() + " back to ready queue");
                running = null;
            } else if (running == null) {
                endGantt(time);
            }
        }
    }

    static PCB chooseNext() {
        List<PCB> ready = data.getReadySnapshot();
        if (ready.isEmpty()) {
            return null;
        }
        if (algorithm == RR) {
            return ready.get(0);
        }

        PCB best = ready.get(0);
        for (PCB p : ready) {
            if (algorithm == SJF) {
                if (p.getBurstTime() < best.getBurstTime()) {
                    best = p;
                } else if (p.getBurstTime() == best.getBurstTime() && cameBefore(p, best)) {
                    best = p;
                }
            } else {
                if (p.getPriority() < best.getPriority()) {
                    best = p;
                } else if (p.getPriority() == best.getPriority() && cameBefore(p, best)) {
                    best = p;
                }
            }
        }
        return best;
    }

    static boolean cameBefore(PCB a, PCB b) {
        List<PCB> all = data.getAllProcesses();
        return all.indexOf(a) < all.indexOf(b);
    }

    static void checkStarvation(int now) {
        for (PCB p : data.getReadySnapshot()) {
            int waited = now - p.getReadyEntryTime();
            int limit = p.getReadyCountOnEntry() * 5;

            if (waited > limit) {
                if (!p.isStarved()) {
                    p.setStarved(true);
                    System.out.println("[Time " + now + " ms] Process " + p.getId() + " is starved");
                } else {
                    int sinceStarved = waited - (limit + 1);
                    if (sinceStarved % 4 == 0 && p.getPriority() > 1) {
                        p.setPriority(p.getPriority() - 1);
                        System.out.println("[Time " + now + " ms] Aging: Process " + p.getId()
                                + " priority is now " + p.getPriority());
                    }
                }
            }
        }
    }

    static void startGantt(String name, int time) {
        int last = ganttNames.size() - 1;
        // same process (or IDLE) continues right after itself: extend the last block
        if (last >= 0 && ganttNames.get(last).equals(name) && ganttEnds.get(last) == time) {
            return;
        }
        ganttNames.add(name);
        ganttStarts.add(time);
        ganttEnds.add(time);
    }

    static void endGantt(int time) {
        int last = ganttNames.size() - 1;
        ganttEnds.set(last, time);
    }

    static void printGantt() {
        System.out.println();
        if (ganttNames.isEmpty()) {
            System.out.println("No processes were executed.");
            return;
        }
        System.out.println("Gantt Chart:");
        String bars = "";
        String times = "";
        for (int i = 0; i < ganttNames.size(); i++) {
            bars = bars + "| " + ganttNames.get(i) + "\t";
            times = times + ganttStarts.get(i) + "\t";
        }
        bars = bars + "|";
        times = times + ganttEnds.get(ganttEnds.size() - 1);
        System.out.println(bars);
        System.out.println(times);
    }

    static void printTable() {
        System.out.println();
        System.out.println("ID\tBurst\tStart\tEnd\tWaiting\tTurnaround");
        List<PCB> all = data.getAllProcesses();
        if (all.isEmpty()) {
            return;
        }
        double totalWaiting = 0;
        double totalTurnaround = 0;
        for (PCB p : all) {
            System.out.println("P" + p.getId() + "\t" + p.getBurstTime() + "\t" + p.getStartTime() + "\t"
                    + p.getTerminationTime() + "\t" + p.getWaitingTime() + "\t" + p.getTurnaroundTime());
            totalWaiting = totalWaiting + p.getWaitingTime();
            totalTurnaround = totalTurnaround + p.getTurnaroundTime();
        }
        System.out.println();
        System.out.printf("Average waiting time: %.2f ms%n", totalWaiting / all.size());
        System.out.printf("Average turnaround time: %.2f ms%n", totalTurnaround / all.size());
    }

    static void printStarved() {
        System.out.println();
        System.out.println("Starved processes:");
        boolean found = false;
        for (PCB p : data.getAllProcesses()) {
            if (p.isStarved()) {
                System.out.println("Process " + p.getId() + " (priority " + p.getOriginalPriority()
                        + " -> " + p.getPriority() + ")");
                found = true;
            }
        }
        if (!found) {
            System.out.println("None");
        }
    }
}
