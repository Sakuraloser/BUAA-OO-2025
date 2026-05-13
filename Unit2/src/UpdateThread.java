import com.oocourse.elevator3.TimableOutput;
import com.oocourse.elevator3.UpdateRequest;

import java.util.HashMap;

public class UpdateThread extends Thread {

    private ElevatorThread elevatorA;
    private ElevatorThread elevatorB;
    private UpdateRequest request;
    private RequestTable mainRequestTable;
    private HashMap<Integer, ElevatorThread> elevatorMap;

    public UpdateThread(ElevatorThread elevatorA, ElevatorThread elevatorB,
                        UpdateRequest request, RequestTable mainRequestTable,
                        HashMap<Integer, ElevatorThread> elevatorMap) {
        this.elevatorA = elevatorA;
        this.elevatorB = elevatorB;
        this.request = request;
        this.mainRequestTable = mainRequestTable;
        this.elevatorMap = elevatorMap;
    }

    @Override
    public void run() {
        int elevatorAId = elevatorA.getElevatorId();
        int elevatorBId = elevatorB.getElevatorId();
        TimableOutput.println(
                String.format("UPDATE-BEGIN-%d-%d", elevatorAId, elevatorBId));
        elevatorA.returnToMainRequestTable();
        elevatorB.returnToMainRequestTable();
        try {
            sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        int transferFloorId = FloorExchange.toNumber(request.getTransferFloor());
        TransferFloor transferFloor = new TransferFloor(transferFloorId);
        UpdateElevator updateElevatorA = new UpdateElevator(elevatorAId, mainRequestTable,
                transferFloor, Type.A);
        UpdateElevator updateElevatorB = new UpdateElevator(elevatorBId, mainRequestTable,
                transferFloor, Type.B);
        updateElevatorB.addTwin(updateElevatorA);
        updateElevatorA.addTwin(updateElevatorB);
        updateElevatorA.start();
        updateElevatorB.start();
        elevatorA.getRequestTable().setOver();
        elevatorB.getRequestTable().setOver();
        synchronized (elevatorMap) {
            elevatorMap.put(elevatorAId, updateElevatorA);
            elevatorMap.put(elevatorBId, updateElevatorB);
        }
        TimableOutput.println(
                String.format("UPDATE-END-%d-%d", elevatorAId, elevatorBId));
    }
}
