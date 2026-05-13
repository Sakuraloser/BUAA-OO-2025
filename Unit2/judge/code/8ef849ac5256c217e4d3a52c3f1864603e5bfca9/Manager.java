import com.oocourse.elevator1.ElevatorInput;
import com.oocourse.elevator1.TimableOutput;
import java.util.HashMap;

public class Manager {
    public void start() {
        TimableOutput.initStartTimestamp();
        ElevatorInput elevatorInput = new ElevatorInput(System.in);
        PassengerQueue queue = new PassengerQueue();
        PassengerFactory factory = new PassengerFactory(elevatorInput,queue);
        Thread input = new Thread(factory);
        input.start();
        HashMap<Integer,Elevator> elevators = new HashMap<>();
        HashMap<Integer,Thread> elevatorThreads = new HashMap<>();
        for (int i = 1; i <= 6; i++) {
            elevators.put(i,new Elevator(i,new PassengerQueue()));
            elevatorThreads.put(i,new Thread(elevators.get(i)));
            elevatorThreads.get(i).start();
        }
        Assigner assigner = new Assigner(queue,elevators,elevatorThreads);
        Thread assign = new Thread(assigner);
        assign.start();
    }
}
