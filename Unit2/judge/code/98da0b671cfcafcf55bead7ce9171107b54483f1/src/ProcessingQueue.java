import com.oocourse.elevator1.PersonRequest;

import java.util.HashMap;
import java.util.PriorityQueue;

public class ProcessingQueue {
    private final HashMap<String, PriorityQueue<PersonRequest>> upRequests = new HashMap<>();
    private final HashMap<String, PriorityQueue<PersonRequest>> downRequests = new HashMap<>();
    private boolean isEnd = false;

    public boolean isUp(PersonRequest request) {
        String fromFloor = request.getFromFloor();
        String toFloor = request.getToFloor();
        return cmp(fromFloor, toFloor) > 0;
    }

    public int cmp(String fromFloor, String toFloor) {
        //1<2,return 1,1>2,return -1
        if (fromFloor.charAt(0) == 'B') {
            if (toFloor.charAt(0) == 'B') {
                return fromFloor.charAt(1) - toFloor.charAt(1);
            }
            else {
                return fromFloor.charAt(1) + toFloor.charAt(1) - 1;
            }
        } else {
            if (toFloor.charAt(0) == 'B') {
                return -(fromFloor.charAt(1) + toFloor.charAt(1) - 1);
            } else {
                return toFloor.charAt(1) - fromFloor.charAt(1);
            }
        }
    }

    public synchronized boolean selectUp(String floor,int peopleCount) {
        double priorityUp = priorityUp(floor,6 - peopleCount);
        double priorityDown = priorityDown(floor,6 - peopleCount);
        for (String floor1:upRequests.keySet()) {
            if (upRequests.get(floor1).isEmpty()) {
                continue;
            } else if (cmp(floor, floor1) >= 0) {
                //floor<floor1
                double tmp = 0;
                for (PersonRequest pr : upRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityUp += tmp / cmp(floor, floor1);

            } else if (cmp(floor, floor1) <= 0) {
                //floor>floor1
                double tmp = 0;
                for (PersonRequest pr : upRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityDown += tmp / cmp(floor1, floor);
            }
        }
        for (String floor1:downRequests.keySet()) {
            if (downRequests.get(floor1).isEmpty()) {
                continue;
            } else if (cmp(floor, floor1) > 0) {
                double tmp = 0;
                for (PersonRequest pr : downRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityUp += tmp / cmp(floor, floor1);
            } else if (cmp(floor, floor1) < 0) {
                double tmp = 0;
                for (PersonRequest pr : downRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityDown += tmp / cmp(floor1, floor);
            }
        }
        return priorityUp >= priorityDown;
    }

    public synchronized boolean needUp(String floor) {
        double priorityUp = 0;
        double priorityDown = 0;
        for (String floor1:upRequests.keySet()) {
            if (upRequests.get(floor1).isEmpty()) {
                continue;
            } else if (cmp(floor, floor1) >= 0) {
                //floor<floor1
                double tmp = 0;
                for (PersonRequest pr : upRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityUp += tmp / cmp(floor, floor1);

            } else if (cmp(floor, floor1) <= 0) {
                //floor>floor1
                double tmp = 0;
                for (PersonRequest pr : upRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityDown += tmp / cmp(floor1, floor);
            }
        }
        for (String floor1:downRequests.keySet()) {
            if (downRequests.get(floor1).isEmpty()) {
                continue;
            } else if (cmp(floor, floor1) > 0) {
                double tmp = 0;
                for (PersonRequest pr : downRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityUp += tmp / cmp(floor, floor1);
            } else if (cmp(floor, floor1) < 0) {
                double tmp = 0;
                for (PersonRequest pr : downRequests.get(floor1)) {
                    tmp += pr.getPriority();
                }
                priorityDown += tmp / cmp(floor1, floor);
            }
        }
        return priorityUp >= priorityDown;

    }

    public synchronized void offerPrIn(PersonRequest request,String floor) {
        if (isUp(request)) {
            if (upRequests.containsKey(floor)) {
                upRequests.get(floor).add(request);
            } else {
                PriorityQueue<PersonRequest> requestList = new PriorityQueue<>(new PrComparator());
                requestList.add(request);
                upRequests.put(floor, requestList);
            }
        } else {
            if (downRequests.containsKey(floor)) {
                downRequests.get(floor).add(request);
            } else {
                PriorityQueue<PersonRequest> requestList = new PriorityQueue<>(new PrComparator());
                requestList.add(request);
                downRequests.put(floor, requestList);
            }
        }

        notifyAll();
    }

    public synchronized void offer(PersonRequest request) {
        String floor = request.getFromFloor();
        if (isUp(request)) {
            if (upRequests.containsKey(floor)) {
                upRequests.get(floor).add(request);
            } else {
                PriorityQueue<PersonRequest> requestList = new PriorityQueue<>(new PrComparator());
                requestList.add(request);
                upRequests.put(floor, requestList);
            }
        } else {
            if (downRequests.containsKey(floor)) {
                downRequests.get(floor).add(request);
            } else {
                PriorityQueue<PersonRequest> requestList = new PriorityQueue<>(new PrComparator());
                requestList.add(request);
                downRequests.put(floor, requestList);
            }
        }

        notifyAll();
    }

    public synchronized PersonRequest peek(String floor,boolean isUp) {
        if (isEmpty() && !isEnd()) {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        if (isUp) {
            if (upRequests.containsKey(floor)) {
                notifyAll();
                return upRequests.get(floor).peek();
            } else {
                notifyAll();
                return null;
            }
        } else {
            if (downRequests.containsKey(floor)) {
                notifyAll();
                return downRequests.get(floor).peek();
            } else {
                notifyAll();
                return null;
            }
        }
    }

    public synchronized PersonRequest poll(String floor,boolean isUp) {
        if (isEmpty() && !isEnd()) {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        if (isUp) {
            if (upRequests.containsKey(floor)) {
                notifyAll();
                return upRequests.get(floor).poll();
            } else {
                notifyAll();
                return null;
            }
        } else {
            if (downRequests.containsKey(floor)) {
                notifyAll();
                return downRequests.get(floor).poll();
            } else {
                notifyAll();
                return null;
            }
        }
    }

    public synchronized boolean isEmptyFloorUp(String floor) {
        if (upRequests.get(floor) == null) {
            return true;
        } else {
            return upRequests.get(floor).isEmpty();
        }
    }

    public synchronized boolean isEmptyFloorDown(String floor) {
        if (downRequests.get(floor) == null) {
            return true;
        } else {
            return downRequests.get(floor).isEmpty();
        }
    }

    public synchronized Integer priorityUp(String floor,int num) {
        if (upRequests.get(floor) == null) {
            return 0;
        } else {
            int priority = 0;
            PriorityQueue<PersonRequest> copy = new PriorityQueue<>(upRequests.get(floor));
            for (int i = 0; i < num && !copy.isEmpty(); i++) {
                PersonRequest item = copy.poll();
                priority += item.getPriority();
            }
            return priority;
        }
    }

    public synchronized Integer priorityDown(String floor,int num) {
        if (downRequests.get(floor) == null) {
            return 0;
        } else {
            int priority = 0;
            PriorityQueue<PersonRequest> copy = new PriorityQueue<>(downRequests.get(floor));
            for (int i = 0; i < num && !copy.isEmpty(); i++) {
                PersonRequest item = copy.poll();
                priority += item.getPriority();
            }
            return priority;
        }
    }

    public synchronized void setEnd() {
        isEnd = true;
        notifyAll();
    }

    public synchronized boolean isEnd() {
        notifyAll();
        return isEnd;
    }

    public synchronized boolean isEmpty() {
        notifyAll();
        boolean isEmpty = true;
        for (PriorityQueue<PersonRequest> requestList : upRequests.values()) {
            if (!requestList.isEmpty()) {
                isEmpty = false;
                break;
            }
        }
        for (PriorityQueue<PersonRequest> requestList : downRequests.values()) {
            if (!requestList.isEmpty()) {
                isEmpty = false;
                break;
            }
        }
        return isEmpty;
    }

}

