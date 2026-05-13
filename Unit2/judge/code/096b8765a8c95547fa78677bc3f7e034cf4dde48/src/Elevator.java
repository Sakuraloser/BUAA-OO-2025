import com.oocourse.elevator1.TimableOutput;

import java.util.ArrayList;
import java.util.HashMap;

public class Elevator extends Thread {

    private long lastTime = -1;
    private int id;
    private int elePersonNum = 0;
    private String eleFloor = "F1";
    private int eleDirection = 1;
    private RequestTable requestTable;
    //private ArrayList<Person> people;//已经在电梯上的乘客
    private Strategy strategy;
    private HashMap<String, ArrayList<Person>> eleMap = new HashMap<>();//目的地所在所有乘客

    public Elevator(int id, RequestTable requestTable) {
        this.id = id;
        this.requestTable = requestTable;
        this.strategy = new Strategy(requestTable);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Advice advice = strategy.getAdvice(eleFloor, elePersonNum,
                        eleDirection, eleMap);
                if (advice == Advice.OVER) {
                    //System.out.println(id);/*TODO*/
                    break;
                } else if (advice == Advice.MOVE) {
                    move();
                } else if (advice == Advice.WAIT) {
                    requestTable.waitRequest();
                } else if (advice == Advice.OPEN) {
                    openAndClose();
                } else if (advice == Advice.REVERSE) {
                    reverse();
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void move() {
        long currentTime = System.currentTimeMillis();
        // 如果第一次移动，那一定得400ms
        if (lastTime == -1) {
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } else if (currentTime - lastTime < 400) {
            try {
                Thread.sleep(400 - currentTime + lastTime);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        int num = Integer.parseInt(eleFloor.substring(1));
        String str;
        if (eleDirection == 1) {
            if (eleFloor.charAt(0) == 'F' && num < 7) {
                num++;
                str = "F" + num;
                eleFloor = str;
                lastTime = TimableOutput.println("ARRIVE-" + eleFloor + "-" + id);
            } else {
                if (num == 1) {
                    str = "F" + "1";
                } else {
                    num--;
                    str = "B" + num;
                }
                eleFloor = str;
                lastTime = TimableOutput.println("ARRIVE-" + eleFloor + "-" + id);
            }
        } else {
            if (eleFloor.charAt(0) == 'B' && num < 4) {
                num++;
                str = "B" + num;
                eleFloor = str;
                lastTime = TimableOutput.println("ARRIVE-" + eleFloor + "-" + id);
            } else {
                if (num == 1) {
                    str = "B" + "1";
                } else {
                    num--;
                    str = "F" + num;
                }
                eleFloor = str;
                lastTime = TimableOutput.println("ARRIVE-" + eleFloor + "-" + id);
            }
        }

    }

    public void openAndClose() {
        TimableOutput.println("OPEN-" + eleFloor + "-" + id);


        /*TODO*/
        //下电梯
        ArrayList<Person> downPerson = eleMap.get(eleFloor);
        if (downPerson != null && !downPerson.isEmpty()) {
            eleMap.remove(eleFloor);
            for (Person person : downPerson) {
                elePersonNum--;
                TimableOutput.println("OUT-" + person.getId() + "-" + eleFloor + "-" + id);
            }
        }

        out();  //不应该下的下电梯
        elePersonNum = 0;

        ArrayList<Person> persons = requestTable.getRequests(eleFloor); //上电梯
        ArrayList<Person> destPerson = new ArrayList<>();
        if (persons != null && !persons.isEmpty()) {
            if (elePersonNum == 0) {
                eleDirection = persons.get(0).getDir();
            }
            for (Person person : persons) {
                if (elePersonNum < 6 && person.getDir() == eleDirection) {
                    destPerson.add(person);
                    elePersonNum++;
                }
            }
            for (Person person : destPerson) {
                String dest = person.getToFloor();
                if (eleMap.containsKey(dest)) {
                    eleMap.get(dest).add(person);
                } else {
                    ArrayList<Person> temp = new ArrayList<>();
                    temp.add(person);
                    eleMap.put(dest, temp);
                }
                requestTable.delRequest(person);
                TimableOutput.println("IN-" + person.getId() + "-" + eleFloor + "-" + id);
            }
        }

        try {
            sleep(400);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        lastTime = TimableOutput.println("CLOSE-" + eleFloor + "-" + id);
    }

    public void reverse() {
        eleDirection = -eleDirection;
    }

    public void out() {
        int num = 1;
        while (num <= 4) {
            String str = "B" + num;
            ArrayList<Person> persons = eleMap.get(str);
            if (persons != null && !persons.isEmpty()) {
                for (Person p : persons) {
                    Person person = new Person(p.getId(), eleFloor, p.getToFloor(),
                            p.getEleId(), p.getPriority());
                    requestTable.addRequest(person);
                    TimableOutput.println("OUT-" + person.getId() + "-" + eleFloor + "-" + id);
                }
                eleMap.remove(str);
            }
            num++;
        }
        num = 1;
        while (num <= 7) {
            String str = "F" + num;
            ArrayList<Person> persons = eleMap.get(str);
            if (persons != null && !persons.isEmpty()) {
                for (Person p : persons) {
                    Person person = new Person(p.getId(), eleFloor, p.getToFloor(),
                            p.getEleId(), p.getPriority());
                    requestTable.addRequest(person);
                    TimableOutput.println("OUT-" + person.getId() + "-" + eleFloor + "-" + id);
                }
                eleMap.remove(str);
            }
            num++;
        }
    }
}
