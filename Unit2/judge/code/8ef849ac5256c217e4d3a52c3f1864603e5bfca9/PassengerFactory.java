import com.oocourse.elevator1.ElevatorInput;
import com.oocourse.elevator1.PersonRequest;
import com.oocourse.elevator1.Request;

public class PassengerFactory implements Runnable {
    private final ElevatorInput elevatorInput;
    private final PassengerQueue passengers;

    public PassengerFactory(ElevatorInput elevatorInput, PassengerQueue passengers) {
        this.elevatorInput = elevatorInput;
        this.passengers = passengers;
    }

    public synchronized Passenger createPassenger() {
        Request request = elevatorInput.nextRequest();
        if (request instanceof PersonRequest) {
            Passenger passenger = new Passenger((PersonRequest) request);
            passengers.offer(passenger);
            return passenger;
        }
        return null;
    }

    @Override
    public void run() {
        while (true) {
            Passenger passenger = createPassenger();
            if (passenger == null) {
                passengers.setEnd();
                try {
                    elevatorInput.close();
                }
                catch (Exception e) {
                    throw new RuntimeException(e);
                }
                break;
            }
        }
        try {
            close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 确保你的 close 方法确实关闭了 elevatorInput
    public void close() throws Exception {
        elevatorInput.close();
    }
}
