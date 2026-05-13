package src;

import com.oocourse.elevator2.PersonRequest;
import com.oocourse.elevator2.Request;
import com.oocourse.elevator2.TimableOutput;

import java.util.ArrayList;
import java.util.Comparator;

public class ElevatorQueue {
    private final ArrayList<PersonRequest> personRequests = new ArrayList<>();
    private boolean isEnd = false;

    public synchronized void wake() {
        notifyAll();
    }

    public synchronized void offer(Request request) {
        if (request instanceof PersonRequest) {
            PersonRequest a = (PersonRequest)request;
            personRequests.add(a);
            personRequests.sort(new Comparator<PersonRequest>() {
                @Override
                public int compare(PersonRequest a, PersonRequest b) {
                    return b.getPriority() - a.getPriority(); //按优先级降序排序
                }
            });
        }
        notifyAll();
    }

    public synchronized boolean isEmpty() {
        return personRequests.isEmpty();
    }

    public synchronized Request pollPerson(int direction,int floor) {
        Request request = null;

        if (direction != 0) { //捎带
            for (PersonRequest a : personRequests) {
                int toFloor = translate(a.getToFloor());
                int fromFloor = translate(a.getFromFloor());
                if ((toFloor - fromFloor) * direction > 0 && fromFloor == floor) { //同方向
                    request = a;
                    personRequests.remove(a);
                    break;
                }
            }
        }
        else { //取主请求
            PersonRequest a = personRequests.get(0);
            if (translate(a.getFromFloor()) == floor) {
                request = a;
                personRequests.remove(a);
            }
        }
        notifyAll();
        return request;
    }

    public synchronized int getTopDirect(int floor) {
        if (personRequests.isEmpty() && !isEnd) {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        int direct = 0;
        if (!personRequests.isEmpty()) {
            direct = goFor(personRequests.get(0), floor);
        }
        return direct;
    }

    public int goFor(Request request,int floor) {
        PersonRequest a = (PersonRequest) request;
        if (translate(a.getFromFloor()) - floor > 0) {
            return 1;
        }
        else if (translate(a.getFromFloor()) - floor < 0) {
            return -1;
        }
        else {
            return 0;
        }
    }

    public synchronized boolean hasIn(int direction,int floor) {
        Request request = null;

        if (personRequests.isEmpty()) {
            return false;
        }

        if (direction != 0) { //捎带
            for (PersonRequest a : personRequests) {
                int toFloor = translate(a.getToFloor());
                int fromFloor = translate(a.getFromFloor());
                if ((toFloor - fromFloor) * direction > 0 && fromFloor == floor) { //同方向
                    request = a;
                    break;
                }
            }
        }
        else { //取主请求
            request = personRequests.get(0);
        }
        return request != null;
    }

    public int translate(String floor) {
        if (floor.charAt(0) == 'B') {
            return -1 * (floor.charAt(1) - '0');
        }
        else {
            return floor.charAt(1) - '1';
        }
    }

    public synchronized void setEnd() {
        isEnd = true;
        notifyAll();
    }

    public synchronized boolean isEnd() {
        return isEnd;
    }

    public synchronized int getLoad() {
        int load = 0;
        for (PersonRequest a:personRequests) {
            int fromFloor = translate(a.getFromFloor());
            int toFloor = translate(a.getToFloor());
            load = load + a.getPriority() * Math.abs(toFloor - fromFloor);
        }
        return load;
    }

    public synchronized void receive(int id) {
        for (PersonRequest a:personRequests) {
            TimableOutput.println(String.format("RECEIVE-%d-%d",a.getPersonId(),id));
        }
    }

    public synchronized int getNum() {
        return personRequests.size();
    }

}
