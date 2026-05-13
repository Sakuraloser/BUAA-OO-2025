package src;

import com.oocourse.elevator2.ElevatorInput;
import com.oocourse.elevator2.PersonRequest;
import com.oocourse.elevator2.Request;
import com.oocourse.elevator2.ScheRequest;

import java.io.IOException;
import java.util.HashMap;

public class InputThread extends Thread {
    private final RequestQueue requestQueue;
    private final HashMap<Integer, ElevatorQueue> queueMap;
    private final HashMap<Integer,ElevatorThread> threadMap;

    public InputThread(RequestQueue requestQueue,HashMap<Integer,
        ElevatorQueue> queueMap,HashMap<Integer,ElevatorThread> threadMap) {
        this.requestQueue = requestQueue;
        this.queueMap = queueMap;
        this.threadMap = threadMap;
    }

    @Override
    public void run() {
        ElevatorInput elevatorInput = new ElevatorInput(System.in);
        while (true) {
            Request request = elevatorInput.nextRequest();
            if (request == null) {
                requestQueue.setEnd();
                break;
            }
            if (request instanceof PersonRequest) {
                requestQueue.offer(request);
            }
            else {
                ScheRequest scheRequest = (ScheRequest) request;
                int id = scheRequest.getElevatorId();
                threadMap.get(id).setSche(scheRequest);
                queueMap.get(id).wake();
            }
        }
        try {
            elevatorInput.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
