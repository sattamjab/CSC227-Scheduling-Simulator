import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class SharedData {
    private final Memory memory = new Memory();
    private final LinkedList<PCB> jobQueue = new LinkedList<>();
    private final LinkedList<PCB> readyQueue = new LinkedList<>();
    private final LinkedList<PCB> suspendQueue = new LinkedList<>();
    private final List<PCB> allProcesses = new ArrayList<>();
    private final List<PCB> terminated = new ArrayList<>();
    private boolean loadingDone;
    private int clock;
    private int requestedTick = -1;
    private int longTermTick = -1;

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

    public synchronized boolean isLoadingDone() {
        return loadingDone;
    }

    public synchronized void awaitLoading() throws InterruptedException {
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

    public synchronized void syncLongTerm() throws InterruptedException {
        requestedTick = clock;
        notifyAll();
        while (longTermTick < clock) {
            wait();
        }
    }

    public synchronized int awaitNextTick(int lastTick) throws InterruptedException {
        while (requestedTick <= lastTick) {
            wait();
        }
        return requestedTick;
    }

    public synchronized void markLongTermDone(int tick) {
        longTermTick = tick;
        notifyAll();
    }

    public synchronized void finishLongTerm() {
        longTermTick = Integer.MAX_VALUE;
        notifyAll();
    }

    public synchronized PCB peekNextJob() {
        return jobQueue.peek();
    }

    public synchronized PCB admitNextJob() {
        PCB next = jobQueue.peek();
        if (next == null || !memory.allocate(next.getMemoryRequired())) {
            return null;
        }
        jobQueue.poll();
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

    public synchronized boolean removeFromReady(PCB p) {
        return readyQueue.remove(p);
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
        terminated.add(p);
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
        if (!suspendQueue.contains(p) || !memory.canFit(p.getMemoryRequired())) {
            return false;
        }
        suspendQueue.remove(p);
        memory.allocate(p.getMemoryRequired());
        addToReady(p);
        return true;
    }

    public synchronized List<PCB> getReadySnapshot() {
        return new ArrayList<>(readyQueue);
    }

    public synchronized List<PCB> getSuspendSnapshot() {
        return new ArrayList<>(suspendQueue);
    }

    public synchronized List<PCB> getAllProcesses() {
        return new ArrayList<>(allProcesses);
    }

    public synchronized List<PCB> getTerminated() {
        return new ArrayList<>(terminated);
    }

    public synchronized boolean isJobQueueEmpty() {
        return jobQueue.isEmpty();
    }

    public synchronized boolean isReadyEmpty() {
        return readyQueue.isEmpty();
    }

    public synchronized boolean isSuspendEmpty() {
        return suspendQueue.isEmpty();
    }

    public synchronized boolean allFinished() {
        return loadingDone && terminated.size() == allProcesses.size();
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
