public class Memory {
    public static final int TOTAL = 2048;
    private int used = 0;

    public boolean canFit(int size) {
        return used + size <= TOTAL;
    }

    public boolean allocate(int size) {
        if (canFit(size)) {
            used = used + size;
            return true;
        }
        return false;
    }

    public void release(int size) {
        used = used - size;
        if (used < 0) {
            used = 0;
        }
    }

    public int getUsed() {
        return used;
    }

    public int getFree() {
        return TOTAL - used;
    }

    public double getUtilization() {
        return (used * 100.0) / TOTAL;
    }
}
