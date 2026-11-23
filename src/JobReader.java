import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class JobReader implements Runnable {
    private final String fileName;
    private final SharedData data;

    public JobReader(String fileName, SharedData data) {
        this.fileName = fileName;
        this.data = data;
    }

    @Override
    public void run() {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("[")) {
                    continue;
                }
                PCB p = parse(line);
                if (p == null) {
                    System.out.println("Thread 1: skipping invalid line " + lineNumber + ": " + line);
                    continue;
                }
                data.addJob(p);
                count++;
            }
            System.out.println("Thread 1: " + count + " processes loaded into the Job Queue");
        } catch (IOException e) {
            System.out.println("Thread 1: cannot read " + fileName + " (" + e.getMessage() + ")");
        } finally {
            data.finishLoading();
        }
    }

    private PCB parse(String line) {
        String[] parts = line.split("[:;]");
        if (parts.length != 4) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            int burst = Integer.parseInt(parts[1].trim());
            int priority = Integer.parseInt(parts[2].trim());
            int memory = Integer.parseInt(parts[3].trim());
            if (burst <= 0 || priority < 1 || priority > 30 || memory <= 0 || memory > Memory.TOTAL) {
                return null;
            }
            return new PCB(id, burst, priority, memory);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
