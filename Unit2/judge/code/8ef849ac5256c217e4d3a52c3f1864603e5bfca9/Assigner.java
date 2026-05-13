import java.util.HashMap;

public class Assigner implements Runnable {
    private final PassengerQueue passengers;
    private final HashMap<Integer, Elevator> elevators;
    private final HashMap<Integer, Thread> elevatorThreads;

    public Assigner(PassengerQueue passengers, HashMap<Integer, Elevator> elevators,
        HashMap<Integer, Thread> elevatorThreads) {
        this.passengers = passengers;
        this.elevators = elevators;
        this.elevatorThreads = elevatorThreads;
    }

    @Override
    public void run() {
        while (true) {
            while (passengers.isEmpty() && !passengers.isEnd()) {
                synchronized (passengers) {
                    try {
                        passengers.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            if (passengers.isEmpty() && passengers.isEnd()) {
                for (Elevator elevator : elevators.values()) {
                    elevator.setEnd();
                    synchronized (elevator) {
                        elevator.notify();
                    }
                }
                break;
            }
            Passenger passenger = passengers.poll();
            if (passenger == null) {
                continue;
            }
            assign(passenger);
        }
    }

    public void assign(Passenger passenger) {
        int elevatorId = passenger.getElevatorId();
        synchronized (elevators.get(elevatorId)) {
            elevators.get(elevatorId).addPassenger(passenger);
            elevators.get(elevatorId).notify();
        }
    }
}
