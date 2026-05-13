import com.oocourse.elevator1.PersonRequest;

import java.util.HashMap;

public class DispatchThread implements Runnable {
    private final RequestQueue requestQueue;
    private final HashMap<Integer,ProcessingQueue> queueMap;

    public DispatchThread(RequestQueue requestQueue, HashMap<Integer,ProcessingQueue> queueMap) {
        this.requestQueue = requestQueue;
        this.queueMap = queueMap;
    }

    @Override
    public void run() {
        while (true) {
            synchronized (requestQueue) {
                while (requestQueue.isEmpty() && !requestQueue.isEnd()) {
                    try {
                        requestQueue.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                if (requestQueue.isEmpty() && requestQueue.isEnd()) {
                    for (ProcessingQueue queue : queueMap.values()) {
                        // TODO: 向电梯线程发出结束信号
                        queue.setEnd();
                    }
                    break;
                }
            }

            PersonRequest request = requestQueue.poll();
            if (request == null) {
                continue;
            }
            dispatch(request);

        }
    }

    private void dispatch(PersonRequest request) {
        int elevatorId = request.getElevatorId();
        queueMap.get(elevatorId).offer(request);
    }

}
