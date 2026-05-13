import com.oocourse.elevator1.TimableOutput;
import java.util.ArrayList;
import java.util.Iterator;

public class Elevator implements Runnable {
    private int currentFloor;
    private boolean doorOpen;
    private final int capacity;
    private int currentLoad;
    private final double speed;
    private final double openTime;
    private Direction direction;
    private final int id;
    private boolean isEnd;
    private final Strategy strategy;

    enum Direction {
        UP, DOWN, IDLE
    }

    private final ArrayList<Integer> targetFloors;
    private final PassengerQueue passengers;
    private final ArrayList<Passenger> passengersIn;
    private final ArrayList<Passenger> passengersOut;
    private final ArrayList<Passenger> passengersWait;

    public Elevator(int id, PassengerQueue passengers) {
        this.passengers = passengers;
        this.currentFloor = 1;
        this.doorOpen = false;
        this.capacity = 6;
        this.currentLoad = 0;
        this.speed = 0.4;
        this.openTime = 0.4;
        this.direction = Direction.IDLE;
        this.id = id;
        this.targetFloors = new ArrayList<>();
        this.isEnd = false;
        this.passengersIn = new ArrayList<>();
        this.passengersOut = new ArrayList<>();
        this.passengersWait = new ArrayList<>();
        this.strategy = new Strategy(id, passengers, passengersOut, passengersWait,
                targetFloors, direction, currentFloor);
    }

    @Override
    public void run() {
        while (true) {
            synchronized (this) {
                if (passengersWait.isEmpty() && isEnd &&
                    passengers.isEmpty() && targetFloors.isEmpty() && passengersIn.isEmpty()) {
                    break;
                }
            }
            strategy.syncState(currentFloor, direction);
            strategy.processNewRequests();
            this.direction = strategy.getDirection();
            strategy.processWaitingPassengers();
            this.direction = strategy.getDirection();
            try {
                if (checkStopCondition()) {
                    arriveAtFloor();
                } else {
                    if (direction == Direction.IDLE) {
                        updateDirection();
                    }
                    if (direction != Direction.IDLE) {
                        boolean moved = move();
                        if (!moved && direction != Direction.IDLE) {
                            // If tried to move but couldn't (e.g., no targets ahead),
                            // re-evaluate direction immediately if needed.
                            updateDirection();
                        }
                    } else {
                        synchronized (this) {
                            if (passengersWait.isEmpty() && isEnd && passengers.isEmpty() &&
                                targetFloors.isEmpty() && passengersIn.isEmpty()) {
                                break;
                            }
                            if (passengersWait.isEmpty() && targetFloors.isEmpty() &&
                                passengers.isEmpty() && !isEnd && passengersIn.isEmpty()) {
                                try {
                                    wait();
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
    }

    private boolean moveUpTo(int floor) throws InterruptedException {
        if (currentFloor < floor) {
            Thread.sleep((long) (speed * 1000));
            currentFloor++;
            strategy.changeCurrentFloor(currentFloor);
            TimableOutput.println(String.format("ARRIVE-%s-%d", translate(currentFloor), id));
            return true;
        }
        return false;
    }

    private boolean moveDownTo(int floor) throws InterruptedException {
        if (currentFloor > floor) {
            Thread.sleep((long) (speed * 1000));
            currentFloor--;
            strategy.changeCurrentFloor(currentFloor);
            TimableOutput.println(String.format("ARRIVE-%s-%d", translate(currentFloor), id));
            return true;
        }
        return false;
    }

    public boolean move() throws InterruptedException {
        if (!targetFloors.isEmpty() && direction != Direction.IDLE) {
            if (direction == Direction.UP) {
                Integer target = null;
                int minAbove = Integer.MAX_VALUE;
                for (int t : targetFloors) {
                    if (t > currentFloor && t < minAbove) {
                        minAbove = t;
                        target = t;
                    }
                }
                if (target != null) {
                    return moveUpTo(target);
                }
            } else { // Direction == DOWN
                Integer target = null;
                int maxBelow = Integer.MIN_VALUE;
                for (int t : targetFloors) {
                    if (t < currentFloor && t > maxBelow) {
                        maxBelow = t;
                        target = t;
                    }
                }
                if (target != null) {
                    return moveDownTo(target);
                }
            }
        }
        return false; // Cannot move (no targets ahead / wrong state)
    }

    private void arriveAtFloor() throws InterruptedException {
        boolean needsOpen = false;
        ArrayList<Passenger> gettingOut = new ArrayList<>();
        Iterator<Passenger> iteratorIn = passengersIn.iterator();
        while (iteratorIn.hasNext()) {
            Passenger passenger = iteratorIn.next();
            if (passenger.getToFloor() == currentFloor) {
                gettingOut.add(passenger);
                iteratorIn.remove();
                needsOpen = true;
            }
        }
        ArrayList<Passenger> gettingIn = new ArrayList<>();
        Iterator<Passenger> iteratorOut = passengersOut.iterator();
        while (iteratorOut.hasNext()) {
            Passenger passenger = iteratorOut.next();
            if (passenger.getFromFloor() == currentFloor && canPickUp(passenger)) {
                gettingIn.add(passenger);
                iteratorOut.remove();
                needsOpen = true;
            } else if (passenger.getFromFloor() == currentFloor) {
                passengersWait.add(passenger);
                iteratorOut.remove();
            }
        }

        if (needsOpen) {
            openDoor();
            for (Passenger p : gettingOut) {
                exit(p);
            }
            for (Passenger p : gettingIn) {
                if (currentLoad < capacity) {
                    enter(p);
                    currentLoad++;
                    if (currentLoad == 1) {
                        if (p.getDirection().equals("UP")) {
                            direction = Direction.UP;
                        }
                        else {
                            direction = Direction.DOWN;
                        }
                        strategy.syncState(currentFloor,direction);
                    }
                    passengersIn.add(p);
                    addTargetFloor(p.getToFloor());
                } else {
                    passengersWait.add(p);
                }
            }
            closeDoor();
        }
        targetFloors.removeIf(floor -> floor == currentFloor);
        updateDirection();
    }

    private boolean checkStopCondition() {
        for (Passenger p : passengersIn) {
            if (p.getToFloor() == currentFloor) {
                return true;
            }
        }
        for (Passenger p : passengersOut) {
            if (p.getFromFloor() == currentFloor && canPickUp(p)) {
                return true;
            }
        }
        return false;
    }

    private boolean canPickUp(Passenger passenger) {
        if (currentLoad >= capacity) {
            return false;
        }
        if (direction == Direction.IDLE) {
            return true;
        }
        // Allow pickup only if passenger direction matches elevator direction
        if (direction == Direction.UP && passenger.getDirection().equals("UP")) {
            return true;
        }
        if (direction == Direction.DOWN && passenger.getDirection().equals("DOWN")) {
            return true;
        }
        return false;
    }

    public synchronized void setEnd() {
        isEnd = true;
        passengers.setEnd();
        notifyAll();
    }

    private void addTargetFloor(int floor) {
        if (!targetFloors.contains(floor)) {
            targetFloors.add(floor);
        }
    }

    public void openDoor() throws InterruptedException {
        this.doorOpen = true;
        TimableOutput.println(String.format("OPEN-%s-%d", translate(currentFloor), id));
        Thread.sleep((long) (openTime * 1000));
    }

    public void closeDoor() {
        this.doorOpen = false;
        TimableOutput.println(String.format("CLOSE-%s-%d", translate(currentFloor), id));
    }

    public void enter(Passenger passenger) {
        TimableOutput.println(String.format("IN-%d-%s-%d", passenger.getId(),
            translate(currentFloor), id));
    }

    public void exit(Passenger passenger) {
        if (currentLoad > 0) {
            currentLoad--;
        }
        TimableOutput.println(String.format("OUT-%d-%s-%d", passenger.getId(),
            translate(currentFloor), id));
    }

    private String translate(int floor) {
        // Assuming floor numbers are 1 to 10 as per example
        if (floor > 0) {
            return "F" + floor;
        } else {
            return "B" + (-floor + 1);
        }
    }

    public PassengerQueue getPassengers() {
        return passengers;
    }

    // 主方法：根据电梯是否载客，分派给不同的辅助方法
    private void updateDirection() {
        if (!passengersIn.isEmpty()) {
            strategy.updateDirectionWithPassengers();
            this.direction = strategy.getDirection();
        } else {
            strategy.updateDirectionWhenEmpty();
            this.direction = strategy.getDirection();
        }
    }

    public synchronized void addPassenger(Passenger passenger) {
        passengers.offer(passenger);
        notifyAll();
    }
}
