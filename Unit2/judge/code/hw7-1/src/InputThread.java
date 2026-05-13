import com.oocourse.elevator3.ElevatorInput;
import com.oocourse.elevator3.PersonRequest;
import com.oocourse.elevator3.Request;
import com.oocourse.elevator3.ScheRequest;
import com.oocourse.elevator3.UpdateRequest;

import java.io.IOException;
import java.util.HashMap;

public class InputThread extends Thread {
    private MainRequestSet mainRequestSet;
    private static HashMap<Integer, RequestTable> mainRequestTable = new HashMap<>();
    private static HashMap<Integer, Integer> dispatchList = new HashMap<>();

    public InputThread() {
        mainRequestSet = new MainRequestSet();
        DispatchThread dispatchThread = new DispatchThread(mainRequestSet);
        dispatchThread.start();
    }

    @Override
    public void run() {
        ElevatorInput elevatorInput = new ElevatorInput(System.in);
        while (true) {
            Request request = elevatorInput.nextRequest();
            // when request == null
            // it means there are no more lines in stdin
            if (request == null) {
                //告诉所有电梯线程结束
                mainRequestSet.setOver(true);
                break;
            } else {
                // a new valid request
                if (request instanceof PersonRequest) {
                    mainRequestSet.addRequest(request);
                    //System.out.println("PersonRequest: " + request);
                } else if (request instanceof ScheRequest) {
                    ScheRequest scheRequest = (ScheRequest) request;
                    ScheInfo scheInfo = new ScheInfo(scheRequest.getElevatorId()
                            , new Floor(scheRequest.getToFloor())
                            , ((int) (scheRequest.getSpeed() * 1000)));
                    mainRequestSet.addscheInfo(scheInfo);
                } else if (request instanceof UpdateRequest) {
                    mainRequestSet.addUpdataRequest((UpdateRequest) request);
                }
            }
        }
        try {
            elevatorInput.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
