import java.util.ArrayList;
import java.util.LinkedList;

public class SharedData {
    private Memory memory = new Memory();
    private LinkedList<PCB> jobQueue = new LinkedList<>();
    private LinkedList<PCB> readyQueue = new LinkedList<>();
    private LinkedList<PCB> suspendQueue = new LinkedList<>();
    private ArrayList<PCB> allProcesses = new ArrayList<>();
    private ArrayList<PCB> finished = new ArrayList<>();
    private boolean loadingDone = false;
    private int clock = 0;

    private int longTermWanted = -1;
    private int longTermDone = -1;
    private int mediumTermWanted = -1;
    private int mediumTermDone = -1;

    public synchronized void addJob(PCB p) {
        p.setState(State.NEW);
        jobQueue.add(p);
        allProcesses.add(p);
        notifyAll();
    }

    public synchronized void finishLoading() {
        loadingDone = true;
        notifyAll();
    }

    public synchronized void waitForLoading() throws InterruptedException {
        while (!loadingDone) {
            wait();
        }
    }

    public synchronized int getClock() {
        return clock;
    }

    public synchronized void advanceClock() {
        clock++;
        notifyAll();
    }

    public synchronized void runLongTerm() throws InterruptedException {
        longTermWanted = clock;
        notifyAll();
        while (longTermDone < clock) {
            wait();
        }
    }

    public synchronized int waitLongTermTurn(int lastTime) throws InterruptedException {
        while (longTermWanted <= lastTime) {
            wait();
        }
        return longTermWanted;
    }

    public synchronized void longTermFinishedTime(int time) {
        longTermDone = time;
        notifyAll();
    }

    public synchronized void stopLongTerm() {
        longTermDone = Integer.MAX_VALUE;
        notifyAll();
    }

    public synchronized void runMediumTerm() throws InterruptedException {
        mediumTermWanted = clock;
        notifyAll();
        while (mediumTermDone < clock) {
            wait();
        }
    }

    public synchronized int waitMediumTermTurn(int lastTime) throws InterruptedException {
        while (mediumTermWanted <= lastTime) {
            wait();
        }
        return mediumTermWanted;
    }

    public synchronized void mediumTermFinishedTime(int time) {
        mediumTermDone = time;
        notifyAll();
    }

    public synchronized void stopMediumTerm() {
        mediumTermDone = Integer.MAX_VALUE;
        notifyAll();
    }

    public synchronized PCB firstJob() {
        return jobQueue.peek();
    }

    public synchronized PCB loadNextJob() {
        PCB next = jobQueue.peek();
        if (next == null) {
            return null;
        }
        if (!memory.allocate(next.getMemoryRequired())) {
            return null;
        }
        jobQueue.remove();
        addToReady(next);
        return next;
    }

    public synchronized void addToReady(PCB p) {
        p.setState(State.READY);
        readyQueue.add(p);
        p.setReadyEntryTime(clock);
        p.setReadyCountOnEntry(readyQueue.size());
        notifyAll();
    }

    public synchronized boolean dispatch(PCB p) {
        if (!readyQueue.remove(p)) {
            return false;
        }
        p.setState(State.RUNNING);
        if (p.getStartTime() == -1) {
            p.setStartTime(clock);
        }
        return true;
    }

    public synchronized void terminate(PCB p) {
        p.setState(State.TERMINATED);
        p.setTerminationTime(clock);
        p.setTurnaroundTime(clock - p.getArrivalTime());
        p.setWaitingTime(p.getTurnaroundTime() - p.getBurstTime());
        memory.release(p.getMemoryRequired());
        finished.add(p);
        notifyAll();
    }

    public synchronized boolean suspend(PCB p) {
        if (!readyQueue.remove(p)) {
            return false;
        }
        memory.release(p.getMemoryRequired());
        p.setState(State.SUSPENDED);
        suspendQueue.add(p);
        notifyAll();
        return true;
    }

    public synchronized boolean resume(PCB p) {
        if (!suspendQueue.contains(p)) {
            return false;
        }
        if (!memory.allocate(p.getMemoryRequired())) {
            return false;
        }
        suspendQueue.remove(p);
        addToReady(p);
        return true;
    }

    public synchronized ArrayList<PCB> getReadySnapshot() {
        return new ArrayList<>(readyQueue);
    }

    public synchronized ArrayList<PCB> getSuspendSnapshot() {
        return new ArrayList<>(suspendQueue);
    }

    public synchronized ArrayList<PCB> getAllProcesses() {
        return new ArrayList<>(allProcesses);
    }

    public synchronized boolean isJobQueueEmpty() {
        return jobQueue.isEmpty();
    }

    public synchronized boolean allFinished() {
        return loadingDone && finished.size() == allProcesses.size();
    }

    public synchronized int getMemoryUsed() {
        return memory.getUsed();
    }

    public synchronized int getMemoryFree() {
        return memory.getFree();
    }

    public synchronized double getMemoryUtilization() {
        return memory.getUtilization();
    }
}
