import com.oocourse.elevator1.PersonRequest;

public class Passenger {
    private final int id;          // 乘客ID
    private final String fromFloor; // 起始楼层
    private final String toFloor;  // 目标楼层
    private final int priority;    // 优先级
    private final int elevatorId;  // 指定电梯ID

    public Passenger(PersonRequest request) {
        this.id = request.getPersonId();
        this.fromFloor = request.getFromFloor();
        this.toFloor = request.getToFloor();
        this.priority = request.getPriority();
        this.elevatorId = request.getElevatorId();
    }

    // 获取乘客ID
    public int getId() {
        return id;
    }

    // 获取起始楼层
    public int getFromFloor() {
        int sign = 0;
        if (fromFloor.charAt(0) == 'F') {
            sign = 1;
        }
        else if (fromFloor.charAt(0) == 'B') {
            sign = -1;
        }
        int num = Integer.parseInt(fromFloor.substring(1));
        if (sign == -1) {
            num = num - 1;
        }
        return num * sign;
    }

    // 获取目标楼层
    public int getToFloor() {
        int sign = 0;
        if (toFloor.charAt(0) == 'F') {
            sign = 1;
        }
        else if (toFloor.charAt(0) == 'B') {
            sign = -1;
        }
        int num = Integer.parseInt(toFloor.substring(1));
        if (sign == -1) {
            num = num - 1;
        }
        return num * sign;
    }

    // 获取优先级
    public int getPriority() {
        return priority;
    }

    // 获取指定电梯ID
    public int getElevatorId() {
        return elevatorId;
    }

    public String getDirection() {
        if (getFromFloor() < getToFloor()) {
            return "UP";
        }
        else {
            return "DOWN";
        }
    }

    @Override
    public String toString() {
        return String.format("Passenger[id=%d, from=%s, to=%s, priority=%d, elevator=%d]",
                id, fromFloor, toFloor, priority, elevatorId);
    }
}
