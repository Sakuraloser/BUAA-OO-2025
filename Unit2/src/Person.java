import com.oocourse.elevator3.PersonRequest;

public class Person extends PersonRequest {

    private String fromFloor;
    private String toFloor;

    public Person(PersonRequest personRequest) {
        super(personRequest.getFromFloor(), personRequest.getToFloor(),
                personRequest.getPersonId(), personRequest.getPriority());
        this.fromFloor = Integer.toString(
                FloorExchange.toNumber(personRequest.getFromFloor()));
        this.toFloor = Integer.toString(
                FloorExchange.toNumber(personRequest.getToFloor()));
    }

    @Override
    public String getFromFloor() {
        return this.fromFloor;
    }

    @Override
    public String getToFloor() {
        return this.toFloor;
    }

    public void setFromFloor(int floor) {
        this.fromFloor = String.valueOf(floor);
    }

    public int getDirection() {
        int fromFloor = Integer.parseInt(getFromFloor());
        int toFloor = Integer.parseInt(getToFloor());
        if (fromFloor < toFloor) {
            return 1;
        } else {
            return -1;
        }
    }

}
