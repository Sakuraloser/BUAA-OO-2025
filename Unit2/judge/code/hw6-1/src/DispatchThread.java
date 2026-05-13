package src;

import com.oocourse.elevator2.PersonRequest;
import com.oocourse.elevator2.Request;
import com.oocourse.elevator2.TimableOutput;

import java.util.HashMap;

public class DispatchThread extends Thread {
    private final RequestQueue requestQueue;
    private final HashMap<Integer, ElevatorQueue> queueMap;
    private final HashMap<Integer, ElevatorThread> threadMap;

    public DispatchThread(RequestQueue requestQueue,
        HashMap<Integer, ElevatorQueue> queueMap,
        HashMap<Integer, ElevatorThread> threadMap) {
        this.requestQueue = requestQueue;
        this.queueMap = queueMap;
        this.threadMap = threadMap;
    }

    @Override
    public void run() {
        while (true) {
            if (requestQueue.isEmpty() && requestQueue.isEnd()) {
                for (ElevatorQueue queue : queueMap.values()) {
                    //向电梯线程发出结束信号
                    queue.setEnd();
                }
                break;
            }


            // TODO: 从orderQueue中取出订单
            Request request = requestQueue.poll();
            if (request == null) {
                continue;
            }
            dispatch(request);
        }
    }

    private void dispatch(Request request) {
        if (request instanceof PersonRequest) {
            //初始化elevatorID
            int elevatorID = 0;
            while (elevatorID == 0) {
                int load = Integer.MAX_VALUE;
                for (ElevatorThread thread:threadMap.values()) {
                    if (thread.getLoad() < load && !thread.isSche()) {
                        load = thread.getLoad();
                        elevatorID = thread.getElevatorId();
                    }
                }
                if (elevatorID == 0) {
                    try {
                        sleep(1000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            PersonRequest a = (PersonRequest) request;
            TimableOutput.println(String.format("RECEIVE-%d-%d",a.getPersonId(),elevatorID));
            if (threadMap.get(elevatorID).getNum() > 10) {
                try {
                    sleep(3500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            queueMap.get(elevatorID).offer(request);
        }
    }
}
