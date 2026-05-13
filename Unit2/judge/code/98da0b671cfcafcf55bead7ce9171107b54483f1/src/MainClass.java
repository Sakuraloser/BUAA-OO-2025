import com.oocourse.elevator1.TimableOutput;

import java.util.HashMap;

public class MainClass {
    public static void main(String[] args) {
        //  初始化时间戳
        TimableOutput.initStartTimestamp();
        // 启动输入线程
        RequestQueue rq = new RequestQueue();
        Thread inputThread = new Thread(new InputThread(rq));
        inputThread.start();
        // 启动调度线程
        HashMap<Integer,ProcessingQueue> queueMap = new HashMap<>();
        Thread dispatchThread = new Thread(new DispatchThread(rq, queueMap));
        dispatchThread.start();
        //启动电梯线程
        for (int i = 1; i <= 6; i++) {
            ProcessingQueue pq = new ProcessingQueue();
            queueMap.put(i, pq);
            Thread elevatorThread = new Thread(new ElevatorThread(i, pq));
            elevatorThread.start();
        }
    }
}
