import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class JobReader implements Runnable {
    private String fileName;
    private SharedData data;

    public JobReader(String fileName, SharedData data) {
        this.fileName = fileName;
        this.data = data;
    }

    public void run() {
        int count = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            String line = reader.readLine();
            while (line != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("[")) {
                    PCB p = readProcess(line);
                    if (p != null) {
                        data.addJob(p);
                        count++;
                    } else {
                        System.out.println("Thread 1: wrong line skipped: " + line);
                    }
                }
                line = reader.readLine();
            }
            reader.close();
            System.out.println("Thread 1: " + count + " processes added to the job queue");
        } catch (IOException e) {
            System.out.println("Thread 1: could not read the file " + fileName);
        }
        data.finishLoading();
    }

    private PCB readProcess(String line) {
        String[] firstPart = line.split(";");
        if (firstPart.length != 2) {
            return null;
        }
        String[] parts = firstPart[0].split(":");
        if (parts.length != 3) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            int burst = Integer.parseInt(parts[1].trim());
            int priority = Integer.parseInt(parts[2].trim());
            int memory = Integer.parseInt(firstPart[1].trim());
            if (burst <= 0 || memory <= 0 || memory > Memory.TOTAL) {
                return null;
            }
            if (priority < 1 || priority > 30) {
                return null;
            }
            return new PCB(id, burst, priority, memory);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
