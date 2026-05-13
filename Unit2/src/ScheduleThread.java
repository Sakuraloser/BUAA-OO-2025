import com.oocourse.elevator3.ScheRequest;
import com.oocourse.elevator3.UpdateRequest;

import java.util.HashMap;
import java.util.Iterator;

public class ScheduleThread extends Thread {

    private RequestTable mainRequestTable;
    private HashMap<Integer, ElevatorThread> elevatorMap;
    private final int numElevators = 6;

    public ScheduleThread(RequestTable requestTable) {
        mainRequestTable = requestTable;
        elevatorMap = new HashMap<>();
        for (int i = 1; i <= numElevators; i++) {
            ElevatorThread elevator = new ElevatorThread(i, mainRequestTable);
            elevator.start();
            elevatorMap.put(i, elevator);
        }
    }

    @Override
    public void run() {
        while (true) {
            if (scheduleIsEnd()) {
                //TimableOutput.println("Schedule is end");
                elevatorMap.forEach((k, v) -> v.getRequestTable().setOver());
                return;
            }
            synchronized (mainRequestTable) {
                while (mainRequestTable.isEmpty() &&
                        (!mainRequestTable.isOver() || !allElevatorsAreWaiting())) {
                    /*TimableOutput.println("schedule thread wait " + mainRequestTable.isEmpty() +
                            ' ' + mainRequestTable.getUpdateRequest() +
                            ' ' + mainRequestTable.isOver() +
                            ' ' + allElevatorsAreWaiting());*/
                    try {
                        mainRequestTable.wait();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            dispatchUpdate();

            ScheRequest scheRequest = mainRequestTable.getScheRequest();
            dispatchSche(scheRequest);

            Person person = mainRequestTable.getPerson();
            dispatchPerson(person);

            if (person == null) {
                person = mainRequestTable.getPerson();
            }

        }
    }

    private void dispatchPerson(Person person) {
        if (person != null) {
            int elevatorId = getBestElevator(person);
            if (elevatorId > 0) {
                ElevatorThread elevator = elevatorMap.get(elevatorId);
                elevator.addWaiter(person);
                mainRequestTable.removePersonRequest(person);
            } else {
                try {
                    sleep(400);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void dispatchSche(ScheRequest scheRequest) {
        if (scheRequest != null) {
            int elevatorId = scheRequest.getElevatorId();
            ElevatorThread elevator = elevatorMap.get(elevatorId);
            elevator.addScheRequest(scheRequest);
            mainRequestTable.removeScheRequest(scheRequest);
        }
    }

    private void dispatchUpdate() {
        synchronized (mainRequestTable) {
            Iterator<UpdateRequest> iterator =
                    mainRequestTable.getUpdateRequestMap().keySet().iterator();
            while (iterator.hasNext()) {
                UpdateRequest request = iterator.next();
                if (request != null) {
                    int elevatorAId = request.getElevatorAId();
                    int elevatorBId = request.getElevatorBId();
                    ElevatorThread elevatorA = elevatorMap.get(elevatorAId);
                    ElevatorThread elevatorB = elevatorMap.get(elevatorBId);
                    elevatorA.setUpdate();
                    elevatorB.setUpdate();
                    if (elevatorA.readyUpdate() && elevatorB.readyUpdate()) {
                        UpdateThread updateThread = new UpdateThread(elevatorA, elevatorB,
                                request, mainRequestTable, elevatorMap);
                        updateThread.start();
                        iterator.remove();
                        mainRequestTable.decreaseRequestCount();
                    } else if (mainRequestTable.unassignedUpdateRequest(request)) {
                        elevatorA.addUpdateRequest(request);
                        elevatorB.addUpdateRequest(request);
                        mainRequestTable.setAssigned(request);
                    }
                }
            }
        }
    }

    public int getBestElevator(Person person) {
        int closestElevator = 0;
        int closestDistance = Integer.MAX_VALUE;
        synchronized (elevatorMap) {
            for (int elevatorId : elevatorMap.keySet()) {
                ElevatorThread elevator = elevatorMap.get(elevatorId);
                int distance = elevator.calculateDistance(person);
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closestElevator = elevatorId;
                }
            }
        }
        return closestElevator;
    }

    public boolean scheduleIsEnd() {
        return mainRequestTable.isEmpty() && mainRequestTable.isOver()
                && allRequestsFinished() && allElevatorsAreWaiting();
    }

    public boolean allRequestsFinished() {
        for (ElevatorThread elevator : elevatorMap.values()) {
            if (!elevator.getRequestTable().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public boolean allElevatorsAreWaiting() {
        for (ElevatorThread elevator : elevatorMap.values()) {
            if (!elevator.isWaiting()) {
                //TimableOutput.println("elevator " + elevator.getElevatorId() + " is not waiting");
                return false;
            }
        }
        return true;
    }

}

