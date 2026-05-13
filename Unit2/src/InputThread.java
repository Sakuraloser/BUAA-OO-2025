import com.oocourse.elevator3.ElevatorInput;
import com.oocourse.elevator3.PersonRequest;
import com.oocourse.elevator3.Request;
import com.oocourse.elevator3.ScheRequest;
import com.oocourse.elevator3.UpdateRequest;

import java.io.IOException;

public class InputThread extends Thread {

    private RequestTable mainRequestTable;
    private ScheduleThread schedule;

    public InputThread() {
        this.mainRequestTable = new RequestTable();
        this.schedule = new ScheduleThread(mainRequestTable);
        this.schedule.start();
    }

    @Override
    public void run() {
        try {
            ElevatorInput elevatorInput = new ElevatorInput(System.in);
            while (true) {
                Request request = elevatorInput.nextRequest();
                if (request == null) {
                    mainRequestTable.setOver();
                    break;
                } else {
                    if (request instanceof PersonRequest) {
                        Person person = new Person((PersonRequest) request);
                        mainRequestTable.addPersonRequest(person);
                    } else if (request instanceof ScheRequest) {
                        ScheRequest scheRequest = (ScheRequest) request;
                        mainRequestTable.addScheRequest(scheRequest);
                    } else if (request instanceof UpdateRequest) {
                        UpdateRequest updateRequest = (UpdateRequest) request;
                        mainRequestTable.addUpdateRequest(updateRequest);
                    }
                }
            }
            elevatorInput.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

