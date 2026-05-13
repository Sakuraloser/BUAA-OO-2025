import com.oocourse.elevator3.PersonRequest;
import com.oocourse.elevator3.Request;
import com.oocourse.elevator3.TimableOutput;

import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.Semaphore;

public class Elevator {
    private MainRequestSet mainRequestSet;
    private boolean isSche = false;
    private String id;
    private RequestTable requestTable;
    public static final int CAPACITY = 6;
    private int speed = 400;
    public static final int TSTOP = 1000;
    //TODO:可能存在找过容量的bug
    private Floor currentFloor = new Floor(0);
    private int direction = 1;
    private HashSet<Person> peopleInElevator = new HashSet<Person>();
    //update变量
    private boolean isUpdata = false;
    private Floor maxFloor = new Floor(6);
    private Floor minFloor = new Floor(-4);
    private String updateType = "";
    private Floor transferFloor = null;
    private Gemini gemini;
    private Semaphore semaphore = new Semaphore(1);
    //Optimize: record lastTime

    public Elevator(String id, RequestTable requestTable, MainRequestSet mainRequestSet) {
        this.id = id;
        this.requestTable = requestTable;
        this.mainRequestSet = mainRequestSet;
    }

    public String getUpdateType() {
        return updateType;
    }

    public Floor getMaxFloor() {
        return maxFloor;
    }

    public Floor getMinFloor() {
        return minFloor;
    }

    public boolean isSche() {
        return isSche;
    }

    public boolean isUpdata() {
        return isUpdata;
    }

    int getPeopleNum() {
        return peopleInElevator.size();
    }

    Floor getCurrentFloor() {
        return currentFloor;
    }

    int getDirection() {
        return direction;
    }

    void setDirection(int newDirection) {
        direction = newDirection;
    }

    RequestTable getRequestTable() {
        return requestTable;
    }

    Advice getAdvice() {
        //如果电梯处于调度状态，则进行调度
        if (requestTable.isSche()) {
            return Advice.SCHE;
        }
        //如果电梯正在改装
        if (requestTable.isUpdate()) {
            return Advice.UPDATE;
        }
        //如果电梯在transferFloor
        if (currentFloor.equals(transferFloor)) {
            return Advice.LEAVE;
        }
        //如果有人可以进出，则打开门
        if (needOpenDoorIn() || needOpenDoorOut()) {
            return Advice.OPEN;
        }
        //否则，如果有人在电梯里，则需要移动
        if (!peopleInElevator.isEmpty()) {
            return Advice.MOVE;
        } else {
            //如果这个电梯的等待队列为空
            if (requestTable.isEmpty()) {
                if (requestTable.isOver()) {
                    return Advice.OVER;
                } else {
                    return Advice.WAIT;
                }
            }
            //如果这个电梯还有人在等
            else {
                if (requestTable.hasReqInDirection(direction, currentFloor)) {
                    return Advice.MOVE;
                } else {
                    return Advice.REVERSE;
                }
            }
        }
        // TODO: implement logic to get advice based on situation

    }

    boolean needOpenDoorIn() {
        if (peopleInElevator.size() == 6) {
            return false;
        }
        for (Person person : requestTable.getPersonQueue(currentFloor)) {
            if (person.getFromFloor().equals(currentFloor) && person.getDirection() == direction) {
                return true;
            }
        }
        return false;
    }

    boolean needOpenDoorOut() {
        for (Person person : peopleInElevator) {
            if (person.getToFloor().equals(currentFloor)) {
                return true;
            }
        }
        return false;
    }

    void leave() {
        TimableOutput.println("OPEN-" + currentFloor.toString() + "-" + id);
        Iterator<Person> iteratorIn = peopleInElevator.iterator();
        while (iteratorIn.hasNext()) {
            Person person = iteratorIn.next();
            //如果到达了目标楼层
            if (person.getToFloor().equals(currentFloor)) {
                TimableOutput.println("OUT-S-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                iteratorIn.remove();
            } else if (direction == 1 && person.getToFloor().distanceTo(currentFloor) > 0) {
                TimableOutput.println("OUT-F-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                iteratorIn.remove();
                person.setFromFloor(currentFloor);
                synchronized (requestTable) {
                    Request request = new PersonRequest(person.getFromFloor().toString()
                            , person.getToFloor().toString(), person.getId(), person.getPriority());
                    mainRequestSet.addRequest(request);
                }
            } else if (direction == -1 && person.getToFloor().distanceTo(currentFloor) < 0) {
                TimableOutput.println("OUT-F-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                iteratorIn.remove();
                person.setFromFloor(currentFloor);
                synchronized (requestTable) {
                    Request request = new PersonRequest(person.getFromFloor().toString()
                            , person.getToFloor().toString(), person.getId(), person.getPriority());
                    mainRequestSet.addRequest(request);
                }
            }
        }
        Iterator<Person> iterator = requestTable.getPersonQueue(currentFloor).iterator();
        while (iterator.hasNext()) {
            Person person = iterator.next();
            if (person.getFromFloor().equals(currentFloor)
                    && peopleInElevator.size() < CAPACITY) {
                TimableOutput.println("IN-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                peopleInElevator.add(person);
                iterator.remove();
            }
        }
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        TimableOutput.println("CLOSE-" + currentFloor.toString() + "-" + id);
        direction = -direction;
        move();
        gemini.getSemaphore().release();
    }

    void move() {
        try {
            Thread.sleep(speed);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        //如果下一层是最高层
        if (direction == 1 && updateType.equals("B")
                && maxFloor.equals(currentFloor.clone().up())) {
            try {
                gemini.getSemaphore().acquire();
                currentFloor.up();
                TimableOutput.println("ARRIVE-" + currentFloor.toString() + "-" + id);
                return;

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        if (direction == -1 && updateType.equals("A")
                && minFloor.equals(currentFloor.clone().down())) {
            try {
                gemini.getSemaphore().acquire();
                currentFloor.down();
                TimableOutput.println("ARRIVE-" + currentFloor.toString() + "-" + id);
                return;

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        if (direction == 1) {
            currentFloor.up();
        } else if (direction == -1) {
            currentFloor.down();
        }
        TimableOutput.println("ARRIVE-" + currentFloor.toString() + "-" + id);
    }

    void openAndClose() {
        TimableOutput.println("OPEN-" + currentFloor.toString() + "-" + id);
        //把所有人都赶下去
        Iterator<Person> iteratorIn = peopleInElevator.iterator();
        while (iteratorIn.hasNext()) {
            Person person = iteratorIn.next();
            //如果到达了目标楼层
            if (person.getToFloor().equals(currentFloor)) {
                iteratorIn.remove();
                TimableOutput.println("OUT-S-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                continue;
            }
            TimableOutput.println("OUT-F-" + person.getId()
                    + "-" + currentFloor.toString() + "-" + id);
            iteratorIn.remove();
            person.setFromFloor(currentFloor);
            requestTable.addPerson(currentFloor, person, isSche, isUpdata);
        }
        //对于电梯外的人
        Iterator<Person> iterator = requestTable.getPersonQueue(currentFloor).iterator();
        int isFirst = 1;
        //以优先级最高的人为准方向，同方向的人一起上
        while (iterator.hasNext()) {
            Person person = iterator.next();
            if (person.getToFloor().equals(currentFloor)) {
                iterator.remove();
                continue;
            }
            if (isFirst == 1 && person.getFromFloor().equals(currentFloor)
                    && peopleInElevator.size() < CAPACITY) {
                TimableOutput.println("IN-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                peopleInElevator.add(person);
                iterator.remove();
                direction = person.getDirection();
                isFirst = 0;
            } else if (person.getFromFloor().equals(currentFloor)
                    && person.getDirection() == direction
                    && peopleInElevator.size() < CAPACITY) {
                TimableOutput.println("IN-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                peopleInElevator.add(person);
                iterator.remove();
            }
        }
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        TimableOutput.println("CLOSE-" + currentFloor.toString() + "-" + id);
    }

    void sche() {
        this.isSche = true;
        //1.送人，赶人，带上目标人
        getOff();
        //2.开始移动
        TimableOutput.println("SCHE-BEGIN-" + id);
        backToMain();
        int distance = currentFloor.distanceTo(requestTable.getScheToFloor());
        //如果正在向上走and当前楼层在目标楼层上方
        if (direction == 1 && distance > 0) {
            setDirection(-direction);
        } else if (direction == -1 && distance < 0) {
            setDirection(-direction);
        }
        speed = requestTable.getScheSpeed();
        for (int i = 0; i < Math.abs(distance); i++) {
            move();
        }
        speed = 400;
        //3.到达目标楼层，开始下人
        TimableOutput.println("OPEN-" + currentFloor.toString() + "-" + id);
        //下人
        Iterator<Person> iteratorIn1 = peopleInElevator.iterator();
        while (iteratorIn1.hasNext()) {
            Person person = iteratorIn1.next();
            iteratorIn1.remove();
            TimableOutput.println("OUT-S-" + person.getId()
                    + "-" + currentFloor.toString() + "-" + id);
        }
        try {
            Thread.sleep(TSTOP);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        TimableOutput.println("CLOSE-" + currentFloor.toString() + "-" + id);
        //重新派遣
        synchronized (requestTable) {
            TimableOutput.println("SCHE-END-" + id);
            backToMain();
            this.isSche = false;
            requestTable.setSche(false);
        }
    }

    void backToMain() {

        for (int i = -4; i < 7; i++) {
            Iterator<Person> iterator = requestTable.getPersonQueue(new Floor(i)).iterator();
            while (iterator.hasNext()) {
                Person person = iterator.next();
                Request request = new PersonRequest(person.getFromFloor().toString()
                        , person.getToFloor().toString(), person.getId(), person.getPriority());
                mainRequestSet.addRequest(request);
                iterator.remove();
            }

        }
    }

    void getOff() {
        TimableOutput.println("OPEN-" + currentFloor.toString() + "-" + id);
        Iterator<Person> iteratorIn = peopleInElevator.iterator();
        while (iteratorIn.hasNext()) {
            Person person = iteratorIn.next();
            //如果到达了目标楼层
            if (person.getToFloor().equals(currentFloor)) {
                TimableOutput.println("OUT-S-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                iteratorIn.remove();
            } else if (person.getToFloor().equals(requestTable.getScheToFloor()) && isSche) {
                continue;
            } else {
                TimableOutput.println("OUT-F-" + person.getId()
                        + "-" + currentFloor.toString() + "-" + id);
                iteratorIn.remove();
                person.setFromFloor(currentFloor);
                requestTable.addPerson(currentFloor, person, isSche, isUpdata);
            }
        }
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        TimableOutput.println("CLOSE-" + currentFloor.toString() + "-" + id);
    }

    void update() {
        //1.下人，赶人
        getOff();
        //2.更新状态量
        if (requestTable.getUpdataType().equals("A")) {
            isUpdata = true;
            updateType = requestTable.getUpdataType();
            minFloor = requestTable.getTransferFloor();
            transferFloor = requestTable.getTransferFloor();
            currentFloor = transferFloor.clone().up();
            gemini = requestTable.getGemini();
            speed = 200;
        } else if (requestTable.getUpdataType().equals("B")) {
            isUpdata = true;
            updateType = requestTable.getUpdataType();
            maxFloor = requestTable.getTransferFloor();
            transferFloor = requestTable.getTransferFloor();
            currentFloor = transferFloor.clone().down();
            gemini = requestTable.getGemini();
            speed = 200;
        }
        //3.进行输出
        gemini.begin(Integer.valueOf(id), updateType);
        gemini.end();
        synchronized (requestTable) {
            backToMain();
            this.isUpdata = false;
            requestTable.setUpdate(false);
        }
    }
}
