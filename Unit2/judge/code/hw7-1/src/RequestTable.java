import com.oocourse.elevator3.TimableOutput;

import java.util.HashMap;
import java.util.concurrent.PriorityBlockingQueue;

public class RequestTable {
    private boolean isSche = false;
    private Floor scheToFloor;
    private int scheSpeed;
    private boolean isUpdate = false;
    private String updataType = "";
    private Floor transferFloor;
    private Gemini gemini;
    private HashMap<Floor, PriorityBlockingQueue<Person>> requestMap;
    private boolean isOver = false;
    private String id;

    public RequestTable(String id) {
        this.id = id;
        this.requestMap = new HashMap<>();
        for (int i = -4; i < 8; i++) {
            requestMap.put(new Floor(i), new PriorityBlockingQueue<Person>());

        }
    }

    public void setUpdate(boolean update) {
        this.isUpdate = update;
    }

    public boolean isUpdate() {
        return isUpdate;
    }

    public synchronized void setGemini(Gemini gemini) {
        this.gemini = gemini;
    }

    public synchronized Gemini getGemini() {
        return gemini;
    }

    public synchronized void setUpdataType(String type) {
        updataType = type;
    }

    public synchronized String getUpdataType() {
        return updataType;
    }

    public synchronized void setTransferFloor(Floor transferFloor) {
        this.transferFloor = transferFloor;
        notifyAll();
    }

    public synchronized Floor getTransferFloor() {
        return transferFloor;
    }

    public int getRequestNum() {
        int numOfRequest = 0;
        for (int i = -4; i < 7; i++) {
            numOfRequest += requestMap.get(new Floor(i)).size();
        }
        return numOfRequest;
    }

    public synchronized void setScheToFloor(Floor scheToFloor) {
        this.scheToFloor = scheToFloor;
        notifyAll();
    }

    public synchronized Floor getScheToFloor() {
        notifyAll();
        return scheToFloor;
    }

    public synchronized void setScheSpeed(int scheSpeed) {
        this.scheSpeed = scheSpeed;
        notifyAll();
    }

    public synchronized int getScheSpeed() {
        return scheSpeed;
    }

    public boolean isSche() {
        return isSche;
    }

    public synchronized void setSche(boolean isSche) {
        this.isSche = isSche;
    }

    public synchronized boolean hasReqInDirection(int direction, Floor curFloor) {
        if (direction == 1) {
            int level = curFloor.getLevel() + 1;
            if (level > 6) {
                return false;
            }
            for (; level < 7; level++) {
                if (!requestMap.get(new Floor(level)).isEmpty()) {
                    return true;
                }
            }
        } else if (direction == -1) {
            int level = curFloor.getLevel() - 1;
            if (level < -4) {
                return false;
            }
            for (; level > -5; level--) {
                if (!requestMap.get(new Floor(level)).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isOver() {
        return isOver;
    }

    public synchronized void waitRequest() {
        try {
            wait(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public synchronized void setOver(boolean over) {
        isOver = over;
        notifyAll();
    }

    public synchronized void addPerson(Floor floor, Person person
            , boolean elevatorIsSche, boolean elevatorIsUpdate) {
        requestMap.get(floor).add(person);
        //防止openandclose中少输出receive
        if (!elevatorIsSche && !elevatorIsUpdate) {
            TimableOutput.println("RECEIVE" + "-" + person.getId() + "-" + id);
        } else if (!isSche && !elevatorIsUpdate) {
            TimableOutput.println("RECEIVE" + "-" + person.getId() + "-" + id);
        } else if (!elevatorIsSche && !isUpdate) {
            TimableOutput.println("RECEIVE" + "-" + person.getId() + "-" + id);
        } else if (!isSche && !isUpdate) {
            TimableOutput.println("RECEIVE" + "-" + person.getId() + "-" + id);
        }
        notifyAll();
    }

    public synchronized PriorityBlockingQueue<Person> getPersonQueue(Floor floor) {
        return requestMap.get(floor);
    }

    public synchronized Boolean isEmpty() {
        for (int i = -4; i < 7; i++) {
            if (!requestMap.get(new Floor(i)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public Person getMostPriorityPerson() {
        Person mostPriorityPerson = null;
        for (PriorityBlockingQueue<Person> queue : requestMap.values()) {
            if (!queue.isEmpty()) {
                if (mostPriorityPerson == null ||
                        queue.peek().getPriority() > mostPriorityPerson.getPriority()) {
                    mostPriorityPerson = queue.peek();
                }
            }
        }
        return mostPriorityPerson;
    }

}
