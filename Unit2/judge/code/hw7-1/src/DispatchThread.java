import com.oocourse.elevator3.PersonRequest;
import com.oocourse.elevator3.UpdateRequest;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;

public class DispatchThread extends Thread {
    private final MainRequestSet mainRequestSet;
    private static final HashMap<Integer, RequestTable> mainRequestTable = new HashMap<>();
    private static final HashMap<Integer, Elevator> elevatorMap = new HashMap<>();//存在只是为了调度中读取数据
    private static HashMap<Integer, Integer> dispatchList = new HashMap<>();
    private static int orderId = -1;

    public DispatchThread(MainRequestSet mainRequestSet) {
        this.mainRequestSet = mainRequestSet;
        for (int i = 1; i < 7; i++) {
            RequestTable requestTable = new RequestTable(String.valueOf(i));
            mainRequestTable.put(i, requestTable);
            Elevator eleveator = new Elevator(String.valueOf(i), requestTable, mainRequestSet);
            elevatorMap.put(i, eleveator);
            ElevatorThread elevatorThread = new ElevatorThread(eleveator); // 创建电梯线程
            elevatorThread.start();
            dispatchList.put(i, 0);
        }
    }

    @Override
    public void run() {
        while (true) {
            synchronized (mainRequestSet) {
                HashSet<ScheInfo> scheInfoSet = mainRequestSet.getScheInfoSet();
                Iterator<ScheInfo> iterator = scheInfoSet.iterator();
                while (iterator.hasNext()) {
                    ScheInfo scheInfo = iterator.next();
                    int elevatorId = scheInfo.getId();
                    int speed = scheInfo.getSpeed();
                    Floor toFloor = scheInfo.getToFloor();
                    mainRequestTable.get(elevatorId).setSche(true);
                    mainRequestTable.get(elevatorId).setScheSpeed(speed);
                    mainRequestTable.get(elevatorId).setScheToFloor(toFloor);
                    iterator.remove();
                }
            }
            synchronized (mainRequestSet) {
                HashSet<UpdateRequest> updateRequestSet = mainRequestSet.getUpdateRequestSet();
                Iterator<UpdateRequest> iterator = updateRequestSet.iterator();
                while (iterator.hasNext()) {
                    UpdateRequest updateRequest = iterator.next();
                    int aid = updateRequest.getElevatorAId();
                    int bid = updateRequest.getElevatorBId();
                    Floor floor = new Floor(updateRequest.getTransferFloor());
                    Gemini gemini = new Gemini();
                    mainRequestTable.get(aid).setUpdate(true);
                    mainRequestTable.get(bid).setUpdate(true);
                    mainRequestTable.get(aid).setGemini(gemini);
                    mainRequestTable.get(bid).setGemini(gemini);
                    mainRequestTable.get(aid).setUpdataType("A");
                    mainRequestTable.get(bid).setUpdataType("B");
                    mainRequestTable.get(aid).setTransferFloor(floor);
                    mainRequestTable.get(bid).setTransferFloor(floor);
                    iterator.remove();
                }
            }
            // when request == null
            // it means there are no more lines in stdin
            if (mainRequestSet.isOver() && isFinished()) {
                //告诉所有电梯线程结束
                for (int i = 1; i < 7; i++) {
                    mainRequestTable.get(i).setOver(true);
                }
                break;
            } else {
                PersonRequest personRequest = (PersonRequest) mainRequestSet.getRequest();
                //System.out.println(personRequest);
                if (personRequest == null) {
                    continue;
                }
                dispatch(personRequest);
            }
        }
    }

    public boolean isFinished() {
        for (int i = 1; i < 7; i++) {
            if (mainRequestTable.get(i).isSche()) {
                if (!mainRequestTable.get(i).isEmpty() || elevatorMap.get(i).getPeopleNum() != 0) {
                    return false;
                }
            }
            if (mainRequestTable.get(i).isUpdate()) {
                if (!mainRequestTable.get(i).isEmpty() || elevatorMap.get(i).getPeopleNum() != 0) {
                    return false;
                }
            }
            if (!mainRequestTable.get(i).getUpdataType().isEmpty()
                    && (!mainRequestTable.get(i).isEmpty()
                    || elevatorMap.get(i).getPeopleNum() != 0)) {
                return false;
            }
        }
        if (!mainRequestSet.isEmpty()) {
            return false;
        }
        return true;
    }

    public static synchronized void dispatch(PersonRequest personRequest) {
        Person person = new Person(personRequest.getPersonId(), personRequest.getPriority()
                , new Floor(personRequest.getFromFloor()), new Floor(personRequest.getToFloor()));
        //int elevatorId = getDispatchIdRandom();
        int elevatorId = DispatchThread.getDispatchIdPara(person);
        //int elevatorId = getDispatchIdOrder();
        synchronized (mainRequestTable.get(elevatorId)) {
            mainRequestTable.get(elevatorId)
                    .addPerson(new Floor(personRequest.getFromFloor()), person
                            , elevatorMap.get(elevatorId).isSche()
                            , elevatorMap.get(elevatorId).isUpdata());
        }
    }

    public static synchronized int getDispatchIdOrder() {
        orderId++;
        return orderId % 6 + 1;
    }

    public static synchronized int getDispatchIdPara(Person person) {
        int resultId = 1;
        int resultScore = Integer.MAX_VALUE;
        for (int i = 1; i < 7; i++) {
            if (needcontinue(person, i)) {
                continue;
            }
            int score = getScore(person, i);
            if (score < resultScore) {
                resultId = i;
                resultScore = score;
            }
        }
        return resultId;
    }

    public static boolean needcontinue(Person person, Integer elevatorId) {
        Elevator elevator = elevatorMap.get(elevatorId);
        if (elevator.getUpdateType().equals("A")) {
            if (person.getFromFloor().distanceTo(elevator.getMinFloor()) < 0) {
                return true;
            }
            if (person.getFromFloor().distanceTo(elevator.getMinFloor()) == 0
                    && person.getDirection() == -1) {
                return true;
            }
        }
        if (elevator.getUpdateType().equals("B")) {
            if (person.getFromFloor().distanceTo(elevator.getMaxFloor()) > 0) {
                return true;
            }
            if (person.getFromFloor().distanceTo(elevator.getMaxFloor()) == 0
                    && person.getDirection() == 1) {
                return true;
            }
        }
        return false;
    }

    public static int getScore(Person newPerson, Integer elevatorId) {
        Elevator elevator = elevatorMap.get(elevatorId);
        RequestTable requestTable = mainRequestTable.get(elevatorId);

        int numOfRequest = requestTable.getRequestNum();//4
        int numOfPeopleIn = elevator.getPeopleNum();//4
        int isSche = requestTable.isSche() ? 1 : 0;//17
        int distance = distance(newPerson.getFromFloor(), elevator.getCurrentFloor()
                , elevator.getDirection());//3
        int[] variables = {numOfRequest, numOfPeopleIn, isSche, distance};
        int result = 1;
        if (distance > 0) {
            result = 4 * numOfRequest +
                    4 * numOfPeopleIn +
                    19 * isSche +
                    3 * distance - 15;
        } else {
            result = 4 * numOfRequest +
                    4 * numOfPeopleIn +
                    19 * isSche +
                    -3 * distance;
        }
        return result;
    }

    private static int distance(Floor fromFloor, Floor currentFloor, Integer direction) {
        return direction * fromFloor.distanceTo(currentFloor);
    }

    private static synchronized int getDispatchIdRandom() {
        int maxId = 0;
        for (int i = 1; i < 7; i++) {
            if (dispatchList.get(i) > maxId) {
                maxId = dispatchList.get(i);
            }
        }
        for (int i = 1; i < 7; i++) {
            if (dispatchList.get(i) < maxId) {
                dispatchList.put(i, dispatchList.get(i) + 1);
                return i;
            }
        }
        Random random = new Random();
        int randomId = random.nextInt(6) + 1;
        dispatchList.put(randomId, maxId + 1);
        return randomId;
    }
}
