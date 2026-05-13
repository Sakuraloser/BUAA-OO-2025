import java.util.ArrayList;
import java.util.HashMap;

public class RequestTable {
    private boolean isEnd = false;
    private int requestNum;
    private HashMap<String, ArrayList<Person>> requestMap = new HashMap<>();

    public synchronized void addRequest(Person person) {
        ArrayList<Person> p = requestMap.get(person.getFromFloor());
        if (p == null) {
            p = new ArrayList<>();
            p.add(person);
        } else { /*TODO*///按优先级放入,优先级高的在前
            int i = 0;
            for (i = 0; i < p.size(); i++) {
                if (p.get(i).getPriority() < person.getPriority()) {
                    p.add(i, person);
                    break;
                } else if (i == p.size() - 1) {
                    p.add(person);
                    break;
                }
            }
        }
        if (p.isEmpty()) {
            p.add(person);
        } //p.add(person);
        requestMap.put(person.getFromFloor(), p);
        requestNum++;
        notifyAll();
    }

    public synchronized void setEnd() {
        isEnd = true;
        notifyAll();
    }

    public synchronized boolean isEnd() {
        return isEnd;
    }

    public synchronized boolean isEmpty() {
        return requestNum == 0;
    }

    public synchronized ArrayList<Person> getRequests(String fromFloor) {
        return requestMap.get(fromFloor);
    }

    public synchronized void delRequest(Person p) {
        ArrayList<Person> per = requestMap.get(p.getFromFloor());
        per.remove(p);
        requestMap.put(p.getFromFloor(), per);
        requestNum--;
    }

    public synchronized void waitRequest() {
        try {
            wait();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        if (requestMap.isEmpty()) {
            return;
        }
    }

    public synchronized HashMap<String, ArrayList<Person>> getRequestMap() {
        return requestMap;
    }
}
