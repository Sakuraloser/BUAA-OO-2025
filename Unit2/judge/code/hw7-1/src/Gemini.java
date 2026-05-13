import com.oocourse.elevator3.TimableOutput;

import java.util.concurrent.Semaphore;

import static java.lang.Thread.sleep;

public class Gemini {
    private int beginCount = 0;
    private int aid = 0;
    private int bid = 0;
    private int endCount = 0;
    private Semaphore semaphore = new Semaphore(1);

    public Semaphore getSemaphore() {
        return semaphore;
    }

    public synchronized void begin(int id, String type) {
        beginCount++;
        if (type.equals("A")) {
            aid = id;
        }
        if (type.equals("B")) {
            bid = id;
        }
        if (beginCount == 2) {
            TimableOutput.println("UPDATE-BEGIN-" + aid + "-" + bid);
            try {
                sleep(1000);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            notifyAll();
        } else {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public synchronized void end() {
        endCount++;
        if (endCount == 2) {
            TimableOutput.println("UPDATE-END-" + aid + "-" + bid);
            notifyAll();
        } else {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
