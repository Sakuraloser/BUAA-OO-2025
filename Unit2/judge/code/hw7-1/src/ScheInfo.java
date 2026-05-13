public class ScheInfo {
    private int id;
    private Floor toFloor;
    private int speed;

    public ScheInfo(int id, Floor toFloor, int speed) {
        this.id = id;
        this.toFloor = toFloor;
        this.speed = speed;
    }

    public int getId() {
        return id;
    }

    public int getSpeed() {
        return speed;
    }

    public Floor getToFloor() {
        return toFloor;
    }
}
