import java.util.ArrayList;

public class PassengerQueue {
    private final ArrayList<Passenger> passengers;
    private boolean isEnd;

    public PassengerQueue() {
        this.passengers = new ArrayList<>();
    }

    public synchronized void offer(Passenger passenger) {
        passengers.add(passenger);
        notify();
    }

    public synchronized Passenger poll() {
        if (passengers.isEmpty()) {
            return null;
        }
        return passengers.remove(findMaxPriority());
    }

    private synchronized int findMaxPriority() {
        int maxPriority = -1;
        int maxPriorityIndex = 0;
        for (int i = 0; i < passengers.size(); i++) {
            Passenger passenger = passengers.get(i);
            if (passenger.getPriority() > maxPriority) {
                maxPriority = passenger.getPriority();
                maxPriorityIndex = i;
            }
        }
        return maxPriorityIndex;
    }

    public synchronized void setEnd() {
        isEnd = true;
        notifyAll();
    }

    public synchronized boolean isEnd() {
        notifyAll();
        return isEnd;
    }

    public synchronized boolean isEmpty() {
        notifyAll();
        return passengers.isEmpty();
    }
}
