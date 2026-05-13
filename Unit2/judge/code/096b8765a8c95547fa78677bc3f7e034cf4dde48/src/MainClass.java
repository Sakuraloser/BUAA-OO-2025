import com.oocourse.elevator1.TimableOutput;

import java.util.ArrayList;

public class MainClass {
    public static void main(String[] args) {
        TimableOutput.initStartTimestamp();

        MainRequest mainRequest = new MainRequest();
        int[] elevatorType = {1, 2, 3, 4, 5, 6};
        ArrayList<RequestTable> requestTable = new ArrayList<>();
        Schedule schedule = new Schedule(mainRequest, requestTable);
        schedule.start();
        for (int i : elevatorType) {
            RequestTable elevatorTable = new RequestTable();
            requestTable.add(elevatorTable);
            Elevator elevator = new Elevator(i, elevatorTable);
            elevator.start();
        }

        InputThread inputThread = new InputThread(mainRequest);
        inputThread.start();
    }
}
