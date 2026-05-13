package src;

import com.oocourse.elevator2.TimableOutput;

import java.util.HashMap;

public class MainClass {
    public static void main(String[] args) {
        TimableOutput.initStartTimestamp();// 初始化时间戳

        int[] elevatorTypes = {1,2,3,4,5,6};
        HashMap<Integer, ElevatorQueue> queueMap = new HashMap<>();
        HashMap<Integer,ElevatorThread> threadMap = new HashMap<>();
        RequestQueue requestQueue = new RequestQueue();
        DispatchThread dispatchThread = new DispatchThread(requestQueue,queueMap,threadMap);
        for (int elevatorType : elevatorTypes) {
            ElevatorQueue queue = new ElevatorQueue();
            queueMap.put(elevatorType, queue);
            ElevatorThread elevatorThread =
                new ElevatorThread(elevatorType, queue);
            threadMap.put(elevatorType,elevatorThread);
            elevatorThread.start();
        }
        InputThread inputThread = new InputThread(requestQueue,queueMap,threadMap);
        inputThread.start();
        dispatchThread.start();
    }
}
