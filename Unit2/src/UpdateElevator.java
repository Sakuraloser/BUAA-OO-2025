public class UpdateElevator extends ElevatorThread {

    private TransferFloor transferFloor;
    private UpdateStrategy strategy;
    private final Type type;
    private UpdateElevator twinElevator;

    private int highFloor;
    private int lowFloor;

    public UpdateElevator(int id, RequestTable mainRequestTable,
                          TransferFloor transferFloor, Type type) {
        super(id, mainRequestTable);
        this.transferFloor = transferFloor;
        super.update(transferFloor.getFloor(), type);
        this.strategy = new UpdateStrategy(getRequestTable(), transferFloor.getFloor());
        this.type = type;
        this.setLimitFloor();
    }

    private void setLimitFloor() {
        if (type == Type.A) {
            highFloor = 11;
            lowFloor = transferFloor.getFloor();
        } else {
            highFloor = transferFloor.getFloor();
            lowFloor = 1;
        }
    }

    @Override
    public void run() {
        while (true) {
            Advice advice = strategy.getAdvice(getCurrentFloor(), getCurrentNum(),
                    getDirection(), type, getDestMap());
            //TimableOutput.println(getElevatorId() + " advice: " + advice);
            if (advice == Advice.OVER) {
                break;
            } else if (advice == Advice.WAIT) {
                //TimableOutput.println("new " + getElevatorId() + " is waiting");
                waiting();
            } else if (advice == Advice.REVERSE) {
                reverse();
            } else if (advice == Advice.MOVE) {
                move();
            } else if (advice == Advice.OPEN) {
                openAndClose(400);
            }
        }
    }

    @Override
    public void move() {
        if (super.sameFloor(transferFloor.getFloor())) {
            super.move();
            transferFloor.release();
        } else if (super.moveToFloor() == transferFloor.getFloor()) {
            transferFloor.get();
            super.move();
            reverse();
        } else {
            super.move();
        }
    }

    @Override
    public void personOut() {
        super.personOut();
        if (getCurrentFloor() == transferFloor.getFloor()) {
            if (type == Type.A) {
                for (int floor = 1; floor < transferFloor.getFloor(); floor++) {
                    floorTempOut(floor);
                }
            } else {
                for (int floor = 11; floor > transferFloor.getFloor(); floor--) {
                    floorTempOut(floor);
                }
            }
        }
    }

    public void addTwin(UpdateElevator twinElevator) {
        this.twinElevator = twinElevator;
    }

    @Override
    public int calculateDistance(Person person) {
        int floor = Integer.parseInt(person.getFromFloor());
        int toFloor = Integer.parseInt(person.getToFloor());
        if (getRequestTable().isFull() || cannotArrive(floor) || transferToTwin(floor, toFloor)) {
            return Integer.MAX_VALUE;
        }
        if (this.getState() == State.WAITING) {
            return Math.abs(getCurrentFloor() - floor) - 20;
        }
        if (getDirection() == (getCurrentFloor() < floor ? 1 : -1)) {
            return Math.abs(getCurrentFloor() - floor);
        } else {
            if (getDirection() == 1) {
                return (highFloor - getCurrentFloor()) + (highFloor - floor);
            } else {
                return (getCurrentFloor() - lowFloor) + (floor - lowFloor);
            }
        }
    }

    private boolean cannotArrive(int floor) {
        boolean outRange =  (type == Type.A && floor < transferFloor.getFloor()) ||
                (type == Type.B && floor > transferFloor.getFloor());
        if (outRange) {
            return outRange;
        }
        int transferFloorId = transferFloor.getFloor();
        return twinElevator.getCurrentFloor() == transferFloorId && floor == transferFloorId;
    }

    private boolean transferToTwin(int fromFloor, int toFloor) {
        if (fromFloor != transferFloor.getFloor()) {
            return false;
        } else {
            return ((type == Type.A && toFloor < transferFloor.getFloor()) ||
                    (type == Type.B && toFloor > transferFloor.getFloor()));
        }
    }

}
