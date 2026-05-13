public class Person {
    private int id;
    private String fromFloor;
    private String toFloor;
    private int elevatorId;
    private int priority;

    private int dir;

    public Person(int id, String fromFloor, String toFloor, int elevatorId, int priority) {
        this.id = id;
        this.fromFloor = fromFloor;
        this.toFloor = toFloor;
        this.elevatorId = elevatorId;
        this.priority = priority;
        if (toFloor.charAt(0) == 'F' && fromFloor.charAt(0) == 'B') {
            this.dir = 1;
        } else if (toFloor.charAt(0) == 'B' && fromFloor.charAt(0) == 'F') {
            this.dir = -1;
        } else if (toFloor.charAt(1) > fromFloor.charAt(1)
                && fromFloor.charAt(0) == 'F') {
            this.dir = 1;
        } else if (toFloor.charAt(1) < fromFloor.charAt(1)
                && fromFloor.charAt(0) == 'B') {
            this.dir = 1;
        } else {
            this.dir = -1;
        }
    }

    public int getId() {
        return id;
    }

    public String getFromFloor() {
        return fromFloor;
    }

    public String getToFloor() {
        return toFloor;
    }

    public int getEleId() {
        return elevatorId;
    }

    public int getPriority() {
        return priority;
    }

    public int getDir() {
        return dir;
    }

    public void setFromFloor(String fromFloor) {
        this.fromFloor = fromFloor;
    }

}
