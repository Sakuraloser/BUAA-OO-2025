import java.util.ArrayList;
import java.util.HashMap;

public class Strategy {

    private RequestTable requestTable;

    Strategy(RequestTable requestTable) {
        this.requestTable = requestTable;
    }

    public Advice getAdvice(String nowFloor, int nowNum, int direction,
                            HashMap<String, ArrayList<Person>> destMap) {
        if (canOpenForOut(nowFloor, destMap)
                || canOpenForIn(nowFloor, nowNum, direction, destMap)) { //判断是否开电梯门
            return Advice.OPEN;
        }
        if (nowNum != 0) { //若电梯里有人
            return Advice.MOVE;
        } else {  //若电梯里没有人
            if (requestTable.isEmpty()) { //如果请求队列中没有人
                if (requestTable.isEnd()) { //如果输入结束，电梯线程结束
                    return Advice.OVER;
                } else { //如果输入未结束，电梯线程等待
                    return Advice.WAIT;
                }
            }
            if (hasReqInOriginDirection(nowFloor, direction)) { //若电梯表有人
                return Advice.MOVE;
            } else { //否则，电梯转向（仅状态改变，电梯不移动）
                return Advice.REVERSE;
            }
        }
    }

    public boolean canOpenForOut(String nowFloor, HashMap<String, ArrayList<Person>> destMap) {
        ArrayList<Person> persons = destMap.get(nowFloor);
        if (persons == null) {
            return false;
        } else {
            for (Person person : persons) {
                if (person.getToFloor().equals(nowFloor)) {
                    return true;
                }
            }
            return false;
        }
    }

    public boolean canOpenForIn(String nowFloor, int nowNum, int direction
            , HashMap<String, ArrayList<Person>> destMap) {
        if (requestTable.getRequests(nowFloor) == null ||
                requestTable.getRequests(nowFloor).isEmpty()) { //|| nowNum == 6) {
            return false;
        } else if (nowNum == 6) {

            ArrayList<Person> persons = new ArrayList<>();
            int num = 1;
            while (num <= 4) {
                String str = "B" + num;
                ArrayList<Person> person = destMap.get(str);
                if (person != null && !person.isEmpty()) {
                    for (Person p : person) {
                        persons.add(p);
                    }
                }
                num++;
            }
            num = 1;
            while (num <= 7) {
                String str = "F" + num;
                ArrayList<Person> person = destMap.get(str);
                if (person != null && !person.isEmpty()) {
                    for (Person p : person) {
                        persons.add(p);
                    }
                }
                num++;
            }
            for (Person p : requestTable.getRequests(nowFloor)) {
                for (Person p1 : persons) {
                    if (p1.getPriority() < p.getPriority() &&
                            p.getDir() == direction) {
                        return true;    // 仅有优先级高且方向相同时换人
                    }
                }
            }
            return false;
        } else {
            for (Person person : requestTable.getRequests(nowFloor)) {
                if (person.getFromFloor().equals(nowFloor)) {
                    if (person.getDir() == direction) {
                        return true;
                    } else if (nowNum == 0) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    public boolean hasReqInOriginDirection(String nowFloor, int direction) {
        if (nowFloor.charAt(0) == 'F') {
            int num = Integer.parseInt(nowFloor.substring(1));
            if (direction == 1) {
                while (num <= 7) {
                    String str = "F" + num;
                    if (whetherEmpty(requestTable, str)) {
                        return true;
                    }
                    num++;
                }
            } else {
                while (num >= 1) {
                    String str = "F" + num;
                    if (whetherEmpty(requestTable, str)) {
                        return true;
                    }
                    num--;
                }
                num = 1;
                while (num <= 4) {
                    String str = "B" + num;
                    if (whetherEmpty(requestTable, str)) {
                        return true;
                    }
                    num++;
                }
            }
        } else {
            int num = Integer.parseInt(nowFloor.substring(1));
            if (direction == 1) {
                while (num >= 1) {
                    String str = "B" + num;
                    if (whetherEmpty(requestTable, str)) {
                        return true;
                    }
                    num--;
                }
                num = 1;
                while (num <= 7) {
                    String str = "F" + num;
                    if (whetherEmpty(requestTable, str)) {
                        return true;
                    }
                    num++;
                }
            } else {
                while (num <= 4) {
                    String str = "B" + num;
                    if (whetherEmpty(requestTable, str)) {
                        return true;
                    }
                    num++;
                }
            }
        }
        return false;
    }

    public boolean whetherEmpty(RequestTable requestTable, String s) {
        return requestTable.getRequests(s) != null
                && !requestTable.getRequests(s).isEmpty();
    }
}
