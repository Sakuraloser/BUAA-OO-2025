import com.oocourse.elevator1.ElevatorInput;
import com.oocourse.elevator1.PersonRequest;
import com.oocourse.elevator1.Request;

import java.io.IOException;

public class InputThread extends Thread {
    private MainRequest mainRequestTable;

    public InputThread(MainRequest mainRequestTable) {
        this.mainRequestTable = mainRequestTable;
    }

    @Override
    public void run() {
        try {
            ElevatorInput elevatorInput = new ElevatorInput(System.in);
            while (true) {
                Request req = elevatorInput.nextRequest();/*TODO*/
                if (req == null) {
                    mainRequestTable.setEnd();
                    break;
                } else {
                    if (req instanceof PersonRequest) {
                        PersonRequest re = (PersonRequest) req;
                        Person person = new Person(re.getPersonId(), re.getFromFloor(),
                                re.getToFloor(), re.getElevatorId(), re.getPriority());
                        mainRequestTable.addRequest(person);
                    }
                }
            }
            elevatorInput.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
