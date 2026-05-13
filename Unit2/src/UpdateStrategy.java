import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class UpdateStrategy {

    private RequestTable requestTable;
    private int transferFloor;

    public UpdateStrategy(RequestTable requestTable, int transferFloor) {
        this.requestTable = requestTable;
        this.transferFloor = transferFloor;
    }

    public Advice getAdvice(int currentFloor, int currentNum, int direction, Type type,
                            HashMap<Integer, ArrayList<Person>> destMap) {
        if (canOpenForOut(currentFloor, type, destMap) ||
                canOpenForIn(currentFloor, currentNum, direction, destMap)) {
            return Advice.OPEN;
        }
        if (currentNum != 0 || currentFloor == transferFloor) {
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

    private boolean canOpenForOut(int currentFloor, Type type,
                                 HashMap<Integer, ArrayList<Person>> destMap) {
        ArrayList<Person> requests = destMap.get(currentFloor);
        if (requests != null) {
            return true;
        }
        if (currentFloor == transferFloor) {
            if (type == Type.A) {
                for (int floor = 1; floor < currentFloor; floor++) {
                    if (destMap.get(floor) != null) {
                        return true;
                    }
                }
            } else {
                for (int floor = 11; floor > currentFloor; floor--) {
                    if (destMap.get(floor) != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean canOpenForIn(int currentFloor, int currentNum, int direction,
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
            } else {
                return currentNum < 6;
            }
        }
    }

    private boolean isSameDirection(int fromFloor, int toFloor, int direction) {
        return ((toFloor > fromFloor && direction == 1) ||
                (toFloor < fromFloor && direction == -1));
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
