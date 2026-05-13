import com.oocourse.elevator3.TimableOutput;
import com.oocourse.elevator3.ScheRequest;
import com.oocourse.elevator3.UpdateRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class ElevatorThread extends Thread {
    private final int id;
    private int currentFloor;
    private int currentNum;
    private int direction;
    private RequestTable requestTable;
    private RequestTable tempRequestTable;
    private HashMap<Integer, ArrayList<Person>> destMap;
    // Destination floor and people waiting for the elevator
    private Strategy strategy;
    private long lastTime;
    private boolean isSche;
    private boolean isWaiting;
    private boolean isUpdate;
    private boolean isOpen;

    private int maxNum = 6;
    private int initialFloor = 5;
    private double speed = 0.4;
    private RequestTable mainRequestTable;

    public ElevatorThread(int id, RequestTable mainRequestTable) {
        this.id = id;
        this.currentFloor = initialFloor;
        this.currentNum = 0;
        this.direction = 1;
        this.requestTable = new RequestTable();
        this.destMap = new HashMap<>();
        this.strategy = new Strategy(requestTable);
        this.lastTime = -1;
        this.isSche = false;
        this.isWaiting = true;
        this.isUpdate = false;
        this.isOpen = false;
        this.tempRequestTable = new RequestTable();
        this.mainRequestTable = mainRequestTable;
    }

    public RequestTable getRequestTable() {
        return requestTable;
    }

    @Override
    public void run() {
        while (true) {
            Advice advice = strategy.getAdvice(currentFloor, currentNum, direction, destMap);
            //TimableOutput.println("Elevator " + id + ' ' + advice.toString());
            if (advice == Advice.OVER) {
                //TimableOutput.println("old Elevator " + id + " is over");
                break;
            } else if (advice == Advice.WAIT) {
                //TimableOutput.println("old " + id + " is waiting");
                waiting();
                //TimableOutput.println("old " + id + "awake");
            } else if (advice == Advice.REVERSE) {
                reverse();
            } else if (advice == Advice.MOVE) {
                move();
            } else if (advice == Advice.OPEN) {
                openAndClose(400);
            } else if (advice == Advice.SCHE) {
                sche();
            } else if (advice == Advice.UPDATE) {
                prepareUpdate();
            }
        }
    }

    public void move() {
        try {
            sleep((long) (speed * 1000));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        /*long currentTime = System.currentTimeMillis();
        if (lastTime == -1) {
            try {
                sleep((long) (speed * 1000));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } else {
            if (currentTime - lastTime < (long) (speed * 1000)) {
                try {
                    sleep((long) (speed * 1000) - (currentTime - lastTime));
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }*/
        if (direction == 1) {
            currentFloor++;
        } else {
            currentFloor--;
        }
        lastTime = TimableOutput.println(
                String.format("ARRIVE-%s-%d", FloorExchange.toString(currentFloor), id));
    }

    public void waiting() {
        isWaiting = true;
        mainRequestTable.notifyThread();
        requestTable.waitRequest();
        isWaiting = false;
    }

    public void openAndClose(long openTime) {
        isOpen = true;
        TimableOutput.println(
                String.format("OPEN-%s-%d", FloorExchange.toString(currentFloor), id));
        personOut();
        personIn();
        try {
            sleep(openTime);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        isOpen = false;
        lastTime = TimableOutput.println(
                String.format("CLOSE-%s-%d", FloorExchange.toString(currentFloor), id));
    }

    private void openAndOutAllAndClose(long openTime) {
        isOpen = true;
        TimableOutput.println(
                String.format("OPEN-%s-%d", FloorExchange.toString(currentFloor), id));
        allPassengersOut();
        try {
            sleep(openTime);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        isOpen = false;
        lastTime = TimableOutput.println(
                String.format("CLOSE-%s-%d", FloorExchange.toString(currentFloor), id));
    }

    public void personOut() {
        ArrayList<Person> outs = destMap.get(currentFloor);
        if (outs == null) {
            return;
        }
        for (Person out : outs) {
            TimableOutput.println(
                    String.format("OUT-S-%d-%s-%d", out.getPersonId(),
                            FloorExchange.toString(currentFloor), id));
        }
        currentNum -= outs.size();
        destMap.remove(currentFloor);
    }

    private void allPassengersOut() {
        personOut();
        for (int floor : destMap.keySet()) {
            ArrayList<Person> tempOuts = destMap.get(floor);
            if (tempOuts == null) {
                continue;
            }
            for (Person out : tempOuts) {
                temporaryOut(out);
            }
        }
        destMap.clear();
        currentNum = 0;
    }

    public void temporaryOut(Person out) {
        TimableOutput.println(
                String.format("OUT-F-%d-%s-%d", out.getPersonId(),
                        FloorExchange.toString(currentFloor), id));
        out.setFromFloor(currentFloor);
        requestTable.addPersonRequest(out);
    }

    public void floorTempOut(int floor) {
        ArrayList<Person> outs = destMap.get(floor);
        if (outs == null) {
            return;
        }
        for (Person out : outs) {
            temporaryOut(out);
            returnPerson(out);
        }
        currentNum -= outs.size();
        destMap.remove(floor);
    }

    public void personIn() {
        CopyOnWriteArrayList<Person> ins =
                requestTable.getPersonRequests(currentFloor);
        if (ins == null) {
            return;
        }
        Iterator<Person> iter = ins.iterator();
        while (currentNum < maxNum && iter.hasNext()) {
            Person in = iter.next();
            if (in.getDirection() == direction) {
                addPassenger(in);
                ins.remove(in);
                currentNum++;
                TimableOutput.println(
                        String.format("IN-%d-%s-%d", in.getPersonId(),
                                FloorExchange.toString(currentFloor), id));
            }
        }
    }

    public void reverse() {
        direction = -direction;
    }

    private void sche() {
        isSche = true;
        ScheRequest scheRequest = requestTable.getScheRequest();
        int toFloor = FloorExchange.toNumber(scheRequest.getToFloor());
        direction = toFloor > currentFloor ? 1 : -1;
        speed = scheRequest.getSpeed();
        lastTime = TimableOutput.println(
                String.format("SCHE-BEGIN-%d", id));
        for (int i = 1; i <= 11; i++) {
            for (Person person : requestTable.getPersonRequests(i)) {
                mainRequestTable.addPersonRequest(person);
            }
        }
        requestTable.resetPersonRequests();
        while (currentFloor != toFloor) {
            move();
        }
        openAndOutAllAndClose(1000);
        speed = 0.4;
        TimableOutput.println(
                String.format("SCHE-END-%d", id));
        requestTable.removeScheRequest(scheRequest);
        isSche = false;
        for (Person person : requestTable.getPersonRequests(currentFloor)) {
            TimableOutput.println(
                    String.format("RECEIVE-%d-%d", person.getPersonId(), id));
        }
    }

    private void prepareUpdate() {
        //TimableOutput.println("Elevator " + id + " is preparing update");
        if (!destMap.isEmpty()) {
            openAndOutAllAndClose(400);
        }
        for (int floor = 1; floor <= 11; floor++) {
            for (Person person : requestTable.getPersonRequests(floor)) {
                tempRequestTable.addPersonRequest(person);
            }
        }
        requestTable.resetPersonRequests();
        requestTable.clearUpdateRequests();
        waiting();
    }

    public void returnToMainRequestTable() {
        for (int floor = 1; floor <= 11; floor++) {
            for (Person person : tempRequestTable.getPersonRequests(floor)) {
                mainRequestTable.addPersonRequest(person);
            }
        }
    }

    public void returnPerson(Person person) {
        mainRequestTable.addPersonRequest(person);
        requestTable.removePersonRequest(person);
    }

    private void addPassenger(Person person) {
        int toFloor = Integer.parseInt(person.getToFloor());
        if (destMap.containsKey(toFloor)) {
            destMap.get(toFloor).add(person);
            destMap.get(toFloor).sort(Comparator.comparingInt(Person::getPriority));
        } else {
            ArrayList<Person> passengers = new ArrayList<>();
            passengers.add(person);
            destMap.put(toFloor, passengers);
        }
        requestTable.removePersonRequest(person);
    }

    public void addWaiter(Person person) {
        if (requestTable.isEmpty() && currentNum == 0) {
            lastTime = TimableOutput.println(
                    String.format("RECEIVE-%d-%d", person.getPersonId(), id));;
        } else {
            TimableOutput.println(
                    String.format("RECEIVE-%d-%d", person.getPersonId(), id));
        }
        requestTable.addPersonRequest(person);
    }

    public void addScheRequest(ScheRequest scheRequest) {
        requestTable.addScheRequest(scheRequest);
    }

    public void addUpdateRequest(UpdateRequest updateRequest) {
        isUpdate = true;
        requestTable.addUpdateRequest(updateRequest);
    }

    public int calculateDistance(Person person) {
        int floor = Integer.parseInt(person.getFromFloor());
        if (isSche || !requestTable.scheEmpty()
                || requestTable.isFull() || isUpdate) {
            return Integer.MAX_VALUE;
        }
        if (this.getState() == State.WAITING) {
            return Math.abs(currentFloor - floor) - 20;
        }
        if (direction == (currentFloor < floor ? 1 : -1)) {
            return Math.abs(currentFloor - floor);
        } else {
            if (direction == 1) {
                return (11 - currentFloor) + (11 - floor);
            } else {
                return (currentFloor - 1) + (floor - 1);
            }
        }
    }

    public boolean readyUpdate() {
        return currentNum == 0 && requestTable.isEmpty() && isWaiting && !isOpen;
    }

    public void update(int transFloor, Type type) {
        if (type == Type.A) {
            currentFloor = transFloor + 1;
            direction = 1;
        } else {
            currentFloor = transFloor - 1;
            direction = -1;
        }
        this.speed = 0.2;
    }

    public void setUpdate() {
        isUpdate = true;
    }

    public boolean sameFloor(int floor) {
        return currentFloor == floor;
    }

    public int moveToFloor() {
        if (direction == 1) {
            return currentFloor + 1;
        } else {
            return currentFloor - 1;
        }
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public int getDirection() {
        return direction;
    }

    public int getCurrentNum() {
        return currentNum;
    }

    public HashMap<Integer, ArrayList<Person>> getDestMap() {
        return destMap;
    }

    public boolean isWaiting() {
        return isWaiting && !isUpdate;
    }

    public int getElevatorId() {
        return id;
    }

}
