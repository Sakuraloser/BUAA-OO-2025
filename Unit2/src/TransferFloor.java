import java.io.Serializable;

public class TransferFloor implements Serializable {
    private static final long serialVersionUID = 23894756L;
    private volatile boolean occupied;
    private final int floor;

    public TransferFloor(int floor) {
        this.occupied = false;
        this.floor = floor;
    }

    public int getFloor() {
        return floor;
    }

    public synchronized void get() {
        while (occupied) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        occupied = true;
        notifyAll();
    }

    public synchronized void release() {
        occupied = false;
        notifyAll();
    }

}
