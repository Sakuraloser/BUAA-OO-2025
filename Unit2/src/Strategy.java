import com.oocourse.elevator3.PersonRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Strategy {

    private RequestTable requestTable;

    public Strategy(RequestTable requestTable) {
        this.requestTable = requestTable;
    }

    public Advice getAdvice(int currentFloor, int currentNum, int direction,
                            HashMap<Integer, ArrayList<Person>> destMap) {
        if (!requestTable.getScheRequests().isEmpty()) {
            return Advice.SCHE;
        }
        if (!requestTable.getUpdateRequestMap().isEmpty()) {
            return Advice.UPDATE;
        }
        if ((canOpenForOut(currentFloor, destMap) ||
                canOpenForIn(currentFloor, currentNum, direction, destMap))) {
            return Advice.OPEN;
        }
        if (currentNum != 0) {
            return Advice.MOVE;
        } else if (requestTable.isEmpty()) {
            if (requestTable.isEmpty() && requestTable.isOver()) {
                return Advice.OVER;
            } else {
                return Advice.WAIT;
            }
        } else if (hasSameDirection(currentFloor, requestTable, direction)) {
            return Advice.MOVE;
        } else {
            return Advice.REVERSE;
        }
    }

    public boolean canOpenForOut(int currentFloor,
                                 HashMap<Integer, ArrayList<Person>> destMap) {
        ArrayList<Person> requests = destMap.get(currentFloor);
        return requests != null;
    }

    public boolean canOpenForIn(int currentFloor, int currentNum, int direction,
                                HashMap<Integer, ArrayList<Person>> destMap) {
        CopyOnWriteArrayList<Person> people = requestTable.getPersonRequests(currentFloor);
        if (people.isEmpty()) {
            return false;
        } else {
            ArrayList<Person> sameDirection = new ArrayList<>();
            for (Person person : people) {
                int toFloor = Integer.parseInt(person.getToFloor());
                if (isSameDirection(currentFloor, toFloor, direction)) {
                    sameDirection.add(person);
                }
            }
            if (sameDirection.isEmpty()) {
                return false;
            } else if (currentNum < 6) {
                return true;
            } else {
                return false;
                //return hasMoreUrgent(currentFloor, destMap, sameDirection);
            }
        }
    }

    private boolean isSameDirection(int fromFloor, int toFloor, int direction) {
        return ((toFloor > fromFloor && direction == 1) ||
                (toFloor < fromFloor && direction == -1));
    }

    public boolean hasMoreUrgent(int currentFloor,
                                         HashMap<Integer, ArrayList<Person>> destMap,
                                         ArrayList<Person> waitList) {
        for (PersonRequest waiter : waitList) {
            for (HashMap.Entry<Integer, ArrayList<Person>> entry : destMap.entrySet()) {
                if (entry.getKey() != currentFloor) {
                    for (PersonRequest stayer : entry.getValue()) {
                        if (waiter.getPriority() > stayer.getPriority()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public int priorDirection(int currentFloor, int priorFloor, int direction) {
        if (priorFloor > currentFloor) {
            return 1;
        } else if (priorFloor < currentFloor) {
            return -1;
        } else {
            return -direction;
        }
    }

    private boolean hasSameDirection(int fromFloor, RequestTable requestTable, int direction) {
        for (int floor = 1; floor <= 11; floor++) {
            if (!requestTable.getPersonRequests(floor).isEmpty() &&
                    isSameDirection(fromFloor, floor, direction)) {
                return true;
            }
        }
        return false;
    }

}
