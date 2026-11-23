public class Memory {
    public static final int TOTAL = 2048;
    private int used;

    public boolean canFit(int mb) {
        return mb <= TOTAL - used;
    }

    public boolean allocate(int mb) {
        if (!canFit(mb)) {
            return false;
        }
        used += mb;
        return true;
    }

    public void release(int mb) {
        used = Math.max(0, used - mb);
    }

    public int getUsed() {
        return used;
    }

    public int getFree() {
        return TOTAL - used;
    }

    public double getUtilization() {
        return used * 100.0 / TOTAL;
    }
}
