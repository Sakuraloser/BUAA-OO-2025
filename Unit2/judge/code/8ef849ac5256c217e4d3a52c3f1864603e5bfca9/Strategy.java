import java.util.ArrayList;
import java.util.Iterator;

public class Strategy {
    private final int id;
    private final PassengerQueue passengers;
    private final ArrayList<Passenger> passengersOut;
    private final ArrayList<Passenger> passengersWait;
    private final ArrayList<Integer> targetFloors;
    private Elevator.Direction direction;
    private int currentFloor;

    public Strategy(int id, PassengerQueue passengers, ArrayList<Passenger> passengersOut,
        ArrayList<Passenger> passengersWait,ArrayList<Integer> targetFloors,
        Elevator.Direction direction,int currentFloor) {
        this.id = id;
        this.passengers = passengers;
        this.passengersOut = passengersOut;
        this.passengersWait = passengersWait;
        this.targetFloors = targetFloors;
        this.direction = direction;
        this.currentFloor = currentFloor;
    }

    public synchronized void processNewRequests() {
        while (!passengers.isEmpty()) {
            Passenger passenger = passengers.poll();
            if (passenger != null && passenger.getElevatorId() == id) {
                if (!schedulePassenger(passenger)) {
                    passengersWait.add(passenger);
                }
            } else if (passenger != null) {
                // Should not happen if queue is specific or ID is checked by caller
                // If shared queue, maybe put back or handle differently
            }
        }
    }

    public void processWaitingPassengers() {
        Iterator<Passenger> iterator = passengersWait.iterator();
        while (iterator.hasNext()) {
            Passenger passenger = iterator.next();
            if (schedulePassenger(passenger)) {
                iterator.remove();
            }
        }
    }

    private boolean schedulePassenger(Passenger passenger) {
        boolean canTakeNow = false;
        if (direction == Elevator.Direction.IDLE) {
            addTargetFloor(passenger.getFromFloor());
            canTakeNow = true;
        } else if (direction == Elevator.Direction.UP && passenger.getDirection().equals("UP") &&
            passenger.getFromFloor() >= currentFloor) {
            addTargetFloor(passenger.getFromFloor());
            canTakeNow = true;
        }
        else if (direction == Elevator.Direction.DOWN && passenger.getDirection().equals("DOWN") &&
            passenger.getFromFloor() <= currentFloor) {
            addTargetFloor(passenger.getFromFloor());
            canTakeNow = true;
        }

        if (canTakeNow) {
            if (!passengersOut.contains(passenger)) { // Avoid duplicates
                passengersOut.add(passenger);
            }
            return true;
        } else {
            return false;
        }
    }

    // 修改后的方法：优先选择优先级最高，同优先级下选择最近的等待乘客
    private Passenger findClosestWaitingPassenger() {
        Passenger bestChoice = null;
        int maxPriority = -1; // 假设优先级是非负整数，-1 表示尚未找到任何乘客
        int minDistanceAtMaxPriority = Integer.MAX_VALUE;

        // 遍历等待列表 (建议加锁如果列表可能被其他线程修改)
        // synchronized (passengersWait) {
        for (Passenger p : passengersWait) {
            int currentPriority = p.getPriority(); // 获取乘客优先级 (需要你的 Passenger 类支持)
            int currentDistance = Math.abs(p.getFromFloor() - currentFloor);

            // 1. 如果当前乘客优先级更高
            if (currentPriority > maxPriority) {
                maxPriority = currentPriority;
                minDistanceAtMaxPriority = currentDistance;
                bestChoice = p;
            }
            // 2. 如果当前乘客优先级与当前最高优先级相同
            else if (currentPriority == maxPriority) {
                // 在相同优先级下，选择距离更近的
                if (currentDistance < minDistanceAtMaxPriority) {
                    minDistanceAtMaxPriority = currentDistance;
                    bestChoice = p;
                }
                // (可选) 如果距离也相同，可以加入其他判断逻辑，例如先来先服务等，但目前保持简单
            }
            // 3. 如果当前乘客优先级更低，则忽略
        }
        // } // end synchronized block

        return bestChoice; // 返回最佳选择的乘客，可能是 null
    }

    public void updateDirectionWithPassengers() {
        Integer nextTarget = findNextTarget(); // 查找下一个合理的目标

        if (nextTarget == null) {
            // 没有需要服务的乘客或目标了 (理论上不应发生，因为 passengersIn 不为空)
            // 或者所有目标都已完成？
            this.direction = Elevator.Direction.IDLE; // 变为 IDLE
        } else if (nextTarget > currentFloor) {
            this.direction = Elevator.Direction.UP;
        } else if (nextTarget < currentFloor) {
            this.direction = Elevator.Direction.DOWN;
        } else {
            // nextTarget == currentFloor
            // 这意味着当前楼层是下一个目标（可能是下客，也可能是同层捎带上客）
            // 保持当前方向或变 IDLE，让 arriveAtFloor 处理停靠
            // 如果这是唯一的剩余目标，可以变 IDLE
            if (targetFloors.size() == 1 && targetFloors.contains(currentFloor)) {
                this.direction = Elevator.Direction.IDLE;
            }
            // 否则，保持当前方向，停靠后会自动移除当前层，下次 update 时会选新目标
        }
    }

    // 辅助方法：当电梯为空时更新方向
    public void updateDirectionWhenEmpty() {
        if (!targetFloors.isEmpty()) {
            // 有目标（通常是去接人），去最近的目标
            int closestTarget = findClosestFloor(targetFloors);
            if (closestTarget > currentFloor) {
                this.direction = Elevator.Direction.UP;
            } else if (closestTarget < currentFloor) {
                this.direction = Elevator.Direction.DOWN;
            } else {
                // 目标就是当前层 (准备接人)
                this.direction = Elevator.Direction.IDLE; // 停在当前层准备开门
            }
        } else if (!passengersWait.isEmpty()) {
            // 没有内部目标，但有人在等。去接最近的等待者。
            Passenger closestWaiter = findClosestWaitingPassenger();
            if (closestWaiter != null) {
                int pickupFloor = closestWaiter.getFromFloor();
                addTargetFloor(pickupFloor); // 确保接人楼层是目标
                if (pickupFloor > currentFloor) {
                    this.direction = Elevator.Direction.UP;
                } else if (pickupFloor < currentFloor) {
                    this.direction = Elevator.Direction.DOWN;
                } else {
                    // 等待者就在当前楼层
                    if (closestWaiter.getDirection().equals("UP")) {
                        this.direction = Elevator.Direction.UP;
                    }
                    else if (closestWaiter.getDirection().equals("DOWN")) {
                        this.direction = Elevator.Direction.DOWN;
                    }
                    else {
                        this.direction = Elevator.Direction.IDLE; // 等待者在当前层，保持 IDLE
                    }
                }
            } else {
                this.direction = Elevator.Direction.IDLE; // 没有找到有效的等待者
            }
        } else {
            // 无乘客、无目标、无等待者
            this.direction = Elevator.Direction.IDLE;
        }
    }

    // 辅助方法：查找下一个合理的目标楼层
    // 考虑当前方向，优先服务同方向请求，然后考虑反向
    // 返回 null 如果没有目标
    private Integer findNextTarget() {
        if (targetFloors.isEmpty()) {
            return null;
        }

        Integer primaryTarget = null;   // 同方向的下一个目标
        Integer secondaryTarget = null; // 反方向的最远目标 (用于掉头)

        if (direction == Elevator.Direction.UP) {
            int minAbove = Integer.MAX_VALUE;
            int maxFloor = Integer.MIN_VALUE; // 记录最高目标楼层
            for (int floor : targetFloors) {
                if (floor > currentFloor && floor < minAbove) {
                    minAbove = floor; // 找到当前楼层之上最近的目标
                }
                if (floor > maxFloor) {
                    maxFloor = floor;
                }
            }
            if (minAbove != Integer.MAX_VALUE) {
                primaryTarget = minAbove;
            } else {
                // 当前楼层之上没有目标了, 考虑掉头去最高的那个目标（如果它在当前楼层之下）
                if (maxFloor != Integer.MIN_VALUE && maxFloor < currentFloor) {
                    secondaryTarget = maxFloor;
                } else if (maxFloor == currentFloor) {
                    primaryTarget = currentFloor; // 唯一的目标在当前层
                }
            }
        } else if (direction == Elevator.Direction.DOWN) {
            int maxBelow = Integer.MIN_VALUE;
            int minFloor = Integer.MAX_VALUE; // 记录最低目标楼层
            for (int floor : targetFloors) {
                if (floor < currentFloor && floor > maxBelow) {
                    maxBelow = floor; // 找到当前楼层之下最近的目标
                }
                if (floor < minFloor) {
                    minFloor = floor;
                }
            }
            if (maxBelow != Integer.MIN_VALUE) {
                primaryTarget = maxBelow;
            } else {
                // 当前楼层之下没有目标了, 考虑掉头去最低的那个目标（如果它在当前楼层之上）
                if (minFloor != Integer.MAX_VALUE && minFloor > currentFloor) {
                    secondaryTarget = minFloor;
                } else if (minFloor == currentFloor) {
                    primaryTarget = currentFloor; // 唯一的目标在当前层
                }
            }
        } else { // direction == IDLE
            // 如果是 IDLE 状态，找最近的目标
            primaryTarget = findClosestFloor(targetFloors);
        }

        // 优先返回同方向目标，否则返回反向目标（如果需要掉头）
        return (primaryTarget != null) ? primaryTarget : secondaryTarget;
    }

    // 辅助方法：从列表中找到距离当前楼层最近的楼层
    private int findClosestFloor(ArrayList<Integer> floors) {
        if (floors == null || floors.isEmpty()) {
            return currentFloor; // 或者抛出异常，理论上不应在空列表上调用
        }
        int closest = floors.get(0);
        int minDiff = Math.abs(closest - currentFloor);
        for (int i = 1; i < floors.size(); i++) {
            int floor = floors.get(i);
            int diff = Math.abs(floor - currentFloor);
            if (diff < minDiff) {
                minDiff = diff;
                closest = floor;
            }
            // 可选：处理距离相等的情况（例如优先向上/向下/不变）
        }
        return closest;
    }

    private void addTargetFloor(int floor) {
        if (!targetFloors.contains(floor)) {
            targetFloors.add(floor);
        }
    }

    public void changeCurrentFloor(int floor) {
        this.currentFloor = floor;
    }

    public Elevator.Direction getDirection() {
        return direction;
    }

    public void syncState(int currentFloor, Elevator.Direction direction) {
        this.currentFloor = currentFloor;
        this.direction = direction;
    }
}
