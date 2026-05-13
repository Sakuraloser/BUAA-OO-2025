package src;

import com.oocourse.elevator2.PersonRequest;
import com.oocourse.elevator2.Request;

import java.util.ArrayList;
import java.util.Comparator;

public class RequestQueue {
    private final ArrayList<PersonRequest> personRequests = new ArrayList<>();
    private boolean isEnd = false;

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

    public synchronized Request poll() {
        if (personRequests.isEmpty() && !isEnd) {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        if (personRequests.isEmpty()) {
            return null;
        }
        notifyAll();
        return personRequests.remove(0);
    }

    public synchronized void setEnd() {
        isEnd = true;
        notifyAll();
    }

    public synchronized boolean isEnd() {
        return isEnd;
    }

    public synchronized boolean isEmpty() {
        return personRequests.isEmpty();
    }
}
