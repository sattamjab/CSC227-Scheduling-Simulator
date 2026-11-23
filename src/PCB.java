public class PCB {
    private final int id;
    private final int burstTime;
    private final int originalPriority;
    private final int memoryRequired;
    private final int arrivalTime;
    private int priority;
    private State state;
    private int remainingTime;
    private int startTime;
    private int terminationTime;
    private int waitingTime;
    private int turnaroundTime;
    private int readyEntryTime;
    private int readyCountOnEntry;
    private boolean starved;

    public PCB(int id, int burstTime, int priority, int memoryRequired) {
        this.id = id;
        this.burstTime = burstTime;
        this.originalPriority = priority;
        this.priority = priority;
        this.memoryRequired = memoryRequired;
        this.arrivalTime = 0;
        this.state = State.NEW;
        this.remainingTime = burstTime;
        this.startTime = -1;
        this.terminationTime = -1;
        this.readyEntryTime = -1;
    }

    public int getId() {
        return id;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getOriginalPriority() {
        return originalPriority;
    }

    public int getMemoryRequired() {
        return memoryRequired;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getTerminationTime() {
        return terminationTime;
    }

    public void setTerminationTime(int terminationTime) {
        this.terminationTime = terminationTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public void setWaitingTime(int waitingTime) {
        this.waitingTime = waitingTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }

    public int getReadyEntryTime() {
        return readyEntryTime;
    }

    public void setReadyEntryTime(int readyEntryTime) {
        this.readyEntryTime = readyEntryTime;
    }

    public int getReadyCountOnEntry() {
        return readyCountOnEntry;
    }

    public void setReadyCountOnEntry(int readyCountOnEntry) {
        this.readyCountOnEntry = readyCountOnEntry;
    }

    public boolean isStarved() {
        return starved;
    }

    public void setStarved(boolean starved) {
        this.starved = starved;
    }

    @Override
    public String toString() {
        return "P" + id + " [burst=" + burstTime + ", priority=" + priority + ", memory=" + memoryRequired
                + " MB, state=" + state + ", remaining=" + remainingTime + "]";
    }
}
