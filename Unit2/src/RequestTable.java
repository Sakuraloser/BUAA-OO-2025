import com.oocourse.elevator3.ScheRequest;
import com.oocourse.elevator3.UpdateRequest;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.CopyOnWriteArrayList;

public class RequestTable {

    private boolean endTag;
    private int requestCount;
    private HashMap<Integer, CopyOnWriteArrayList<Person>> personRequestMap;
    private HashSet<ScheRequest> scheRequestSet;
    private HashMap<UpdateRequest, Integer> updateRequestMap;

    public RequestTable() {
        endTag = false;
        requestCount = 0;
        personRequestMap = new HashMap<>();
        scheRequestSet = new HashSet<>();
        updateRequestMap = new HashMap<>();
        for (int floor = 1; floor <= 11; floor++) {
            personRequestMap.put(floor, new CopyOnWriteArrayList<>());
        }
    }

    public synchronized CopyOnWriteArrayList<Person> getPersonRequests(int floor) {
        return personRequestMap.get(floor);
    }

    public synchronized HashSet<ScheRequest> getScheRequests() {
        return scheRequestSet;
    }

    public synchronized HashMap<UpdateRequest, Integer> getUpdateRequestMap() {
        return updateRequestMap;
    }

    public synchronized void addPersonRequest(Person person) {
        int floor = Integer.parseInt(person.getFromFloor());
        requestCount++;
        personRequestMap.get(floor).add(person);
        personRequestMap.get(floor).sort(Comparator.comparingInt(Person::getPriority).reversed());
        notifyAll();
    }
    
    public synchronized void addScheRequest(ScheRequest scheRequest) {
        requestCount++;
        scheRequestSet.add(scheRequest);
        notifyAll();
    }

    public synchronized void addUpdateRequest(UpdateRequest updateRequest) {
        this.updateRequestMap.put(updateRequest, 0);
        requestCount++;
        notifyAll();
    }

    public synchronized void removePersonRequest(Person person) {
        int floor = Integer.parseInt(person.getFromFloor());
        requestCount--;
        personRequestMap.get(floor).remove(person);
    }

    public synchronized void resetPersonRequests() {
        for (int floor = 1; floor <= 11; floor++) {
            personRequestMap.put(floor, new CopyOnWriteArrayList<>());
        }
        requestCount = scheRequestSet.size() + updateRequestMap.size();
    }
    
    public synchronized void removeScheRequest(ScheRequest scheRequest) {
        requestCount--;
        scheRequestSet.remove(scheRequest);
        notifyAll();
    }

    public synchronized void removeUpdateRequest(UpdateRequest updateRequest) {
        requestCount--;
        updateRequestMap.remove(updateRequest);
        notifyAll();
    }

    public synchronized void clearUpdateRequests() {
        requestCount -= updateRequestMap.size();
        updateRequestMap.clear();
        notifyAll();
    }

    public synchronized boolean unassignedUpdateRequest(UpdateRequest updateRequest) {
        return updateRequestMap.get(updateRequest) == 0;
    }

    public synchronized void setAssigned(UpdateRequest updateRequest) {
        updateRequestMap.put(updateRequest, 1);
    }

    public synchronized boolean isOver() {
        return endTag;
    }

    public synchronized void setOver() {
        endTag = true;
        notifyAll();
    }

    public synchronized boolean isEmpty() {
        return requestCount == 0;
    }

    public synchronized boolean scheEmpty() {
        return scheRequestSet.isEmpty();
    }

    public synchronized boolean isFull() {
        return requestCount >= 10;
    }

    public synchronized void waitRequest() {
        while (isEmpty() && !isOver()) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized Person getPerson() {
        for (int floor = 1; floor <= 11; floor++) {
            CopyOnWriteArrayList<Person> people = personRequestMap.get(floor);
            if (!people.isEmpty()) {
                return people.get(0);
            }
        }
        return null;
    }
    
    public synchronized ScheRequest getScheRequest() {
        if (scheRequestSet.isEmpty()) {
            return null;
        }
        return scheRequestSet.iterator().next();
    }

    public synchronized UpdateRequest getUpdateRequest() {
        if (updateRequestMap.isEmpty()) {
            return null;
        }
        return updateRequestMap.keySet().iterator().next();
    }

    public synchronized void notifyThread() {
        notifyAll();
    }

    public synchronized void decreaseRequestCount() {
        requestCount--;
    }

    public synchronized int getRequestCount() {
        return requestCount;
    }
}
