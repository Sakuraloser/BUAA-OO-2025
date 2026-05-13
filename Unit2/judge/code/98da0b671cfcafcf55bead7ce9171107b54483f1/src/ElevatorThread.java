import com.oocourse.elevator1.PersonRequest;
import com.oocourse.elevator1.TimableOutput;

import java.util.Objects;
import java.util.PriorityQueue;

import static java.lang.Thread.sleep;

public class ElevatorThread implements Runnable {

    private String state;
    private final Integer id;
    private final ProcessingQueue queue;
    private String floor;
    private PriorityQueue<PersonRequest> peopleIn;
    private Integer peopleCount;
    private boolean hasRun;

    public ElevatorThread(Integer id, ProcessingQueue queue) {
        this.id = id;
        this.queue = queue;
        this.peopleIn = new PriorityQueue<>(new PrInComparator());
        this.state = "WAITING";
        this.floor = "F1";
        this.peopleCount = 0;
        this.hasRun = false;
    }

    public void upFloor() {
        switch (floor) {
            case "B4": floor = "B3";
            break;
            case "B3": floor = "B2";
            break;
            case "B2": floor = "B1";
            break;
            case "B1": floor = "F1";
            break;
            case "F1": floor = "F2";
            break;
            case "F2": floor = "F3";
            break;
            case "F3": floor = "F4";
            break;
            case "F4": floor = "F5";
            break;
            case "F5": floor = "F6";
            break;
            case "F6": floor = "F7";
            break;
            default: break;
        }
    }

    public void downFloor() {
        switch (floor) {
            case "F7":floor = "F6";
            break;
            case "F6": floor = "F5";
            break;
            case "F5": floor = "F4";
            break;
            case "F4": floor = "F3";
            break;
            case "F3": floor = "F2";
            break;
            case "F2": floor = "F1";
            break;
            case "F1": floor = "B1";
            break;
            case "B1": floor = "B2";
            break;
            case "B2": floor = "B3";
            break;
            case "B3": floor = "B4";
            break;
            default: break;
        }
    }

    @Override
    public void run() {
        while (true) {
            synchronized (queue) {
                // 只有当队列结束、队列为空且电梯内没有乘客时才退出
                if (queue.isEnd() && queue.isEmpty() && peopleIn.isEmpty()) {
                    if (hasRun) {
                        close();
                    }
                    break;
                }
            }
            if (Objects.equals(state, "WAITING")) {
                operateWait();
            } else if (Objects.equals(state, "UP")) {
                operateUp();
            } else if (Objects.equals(state, "DOWN")) {
                operateDown();
            } else {
                throw new RuntimeException("Unknown state");
            }
        }
    }

    public void open() {
        hasRun = true;
        TimableOutput.println(
            String.format("OPEN-%s-%d",floor,id));
        try {
            sleep(400);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        synchronized (this) {  // 添加同步块
            notifyAll();  // 唤醒等待的线程
        }
    }

    public void peopleOut() {
        PriorityQueue<PersonRequest> newPeopleIn = new PriorityQueue<>(new PrInComparator());
        for (PersonRequest pr : peopleIn) {
            newPeopleIn.add(pr);
        }
        for (PersonRequest pr : peopleIn) {
            if (pr.getToFloor().equals(floor)) {
                newPeopleIn.remove(pr);
                peopleCount--;
                TimableOutput.println(
                    String.format("OUT-%d-%s-%d",pr.getPersonId(),floor,id));
            }
        }
        peopleIn = newPeopleIn;

    }

    public void peopleIn() {
        boolean isUp;
        isUp = state.equals("UP");
        if (isUp) {
            while (peopleCount < 6 && !queue.isEmptyFloorUp(floor)) {
                peopleCount++;
                PersonRequest pr = queue.poll(floor, true);
                TimableOutput.println(
                    String.format("IN-%d-%s-%d", pr.getPersonId(), floor, id));
                peopleIn.add(pr);
            }
            while (!queue.isEmptyFloorUp(floor)) {
                if (queue.peek(floor, isUp).getPriority() > peopleIn.element().getPriority()) {
                    PersonRequest prOut = peopleIn.remove();
                    TimableOutput.println(
                        String.format("OUT-%d-%s-%d", prOut.getPersonId(), floor, id));

                    PersonRequest pr = queue.poll(floor, isUp);
                    TimableOutput.println(
                        String.format("IN-%d-%s-%d", pr.getPersonId(), floor, id));
                    queue.offerPrIn(prOut, floor);
                    peopleIn.add(pr);
                } else {
                    break;
                }
            }
        } else {
            while (peopleCount < 6 && !queue.isEmptyFloorDown(floor)) {
                peopleCount++;
                PersonRequest pr = queue.poll(floor, false);
                TimableOutput.println(
                    String.format("IN-%d-%s-%d", pr.getPersonId(), floor, id));
                peopleIn.add(pr);
            }
            while (!queue.isEmptyFloorDown(floor)) {
                if (queue.peek(floor, isUp).getPriority() > peopleIn.element().getPriority()) {
                    PersonRequest prOut = peopleIn.remove();
                    TimableOutput.println(
                        String.format("OUT-%d-%s-%d", prOut.getPersonId(), floor, id));
                    PersonRequest pr = queue.poll(floor, isUp);
                    TimableOutput.println(
                        String.format("IN-%d-%s-%d", pr.getPersonId(), floor, id));
                    queue.offerPrIn(prOut, floor);
                    peopleIn.add(pr);

                } else {
                    break;
                }
            }
        }

    }

    public void close() {
        TimableOutput.println(
            String.format("CLOSE-%s-%d",floor,id));
    }

    public void eleRun(String direction) {
        try {
            sleep(400);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        if (direction.equals("UP")) {
            upFloor();
        } else if (direction.equals("DOWN")) {
            downFloor();
        } else {
            throw new RuntimeException("Unknown state");
        }
        TimableOutput.println(
            String.format("ARRIVE-%s-%d",floor,id));
        synchronized (this) {  // 添加同步块
            notifyAll();  // 唤醒等待的线程
        }
    }

    public void operateUp() {
        boolean isPeopleOut = false;
        for (PersonRequest pr : peopleIn) {
            if (pr.getToFloor().equals(floor)) {
                isPeopleOut = true;
            }
        }
        if (isPeopleOut) {
            //开门下人
            open();
            peopleOut();
            if (peopleIn.isEmpty()) {
                eleEmptyAfterOut();
            } else {
                if (!queue.isEmptyFloorUp(floor)) {
                    peopleIn();
                }
                close();
                eleRun(state);
            }
        } else {
            if (queue.isEmptyFloorUp(floor) || peopleCount == 6) {
                //电梯人满不开门
                eleRun(state);
            } else {
                open();
                peopleIn();
                close();
                eleRun(state);
            }
        }
    }

    public void operateDown() {
        boolean isPeopleOut = false;
        for (PersonRequest pr : peopleIn) {
            if (pr.getToFloor().equals(floor)) {
                isPeopleOut = true;
            }
        }
        if (isPeopleOut) {
            //开门下人
            open();
            peopleOut();
            if (peopleIn.isEmpty()) {
                eleEmptyAfterOut();
            } else {
                if (!queue.isEmptyFloorDown(floor)) {
                    peopleIn();
                }
                close();
                eleRun(state);
            }
        } else {
            if (queue.isEmptyFloorDown(floor) || peopleCount == 6) {
                //电梯人满不开门
                eleRun(state);
            } else {
                open();
                peopleIn();
                close();
                eleRun(state);
            }
        }
    }

    public void operateWait() {
        synchronized (queue) {
            while (queue.isEmpty() && !queue.isEnd()) {  // 添加结束检查
                try {
                    queue.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            if (queue.isEmpty() && queue.isEnd()) {  // 处理结束情况
                return;
            }
        }
        if (queue.isEmptyFloorUp(floor) && queue.isEmptyFloorDown(floor)) {
            boolean needUp = queue.needUp(floor);
            if (needUp) {
                eleRun("UP");
            } else {
                eleRun("DOWN");
            }
        } else {
            boolean selectUp = queue.selectUp(floor,peopleCount);
            if (selectUp) {
                if (!queue.isEmptyFloorUp(floor)) {
                    state = "UP";
                    open();
                    peopleIn();
                    close();
                }
                eleRun("UP");
            } else {
                if (!queue.isEmptyFloorDown(floor)) {
                    state = "DOWN";
                    open();
                    peopleIn();
                    close();
                }
                eleRun("DOWN");
            }

        }
    }

    public void eleEmptyAfterOut() {
        //电梯空
        state = "WAITING";
        synchronized (queue) {
            while (queue.isEmpty() && !queue.isEnd()) {  // 添加结束检查
                try {
                    queue.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            if (queue.isEmpty() && queue.isEnd()) {  // 处理结束情况
                return;
            }
        }
        if (queue.isEmptyFloorUp(floor) && queue.isEmptyFloorDown(floor)) {
            close();
            boolean needUp = queue.needUp(floor);
            if (needUp) {
                eleRun("UP");
            } else {
                eleRun("DOWN");
            }
        } else {
            boolean selectUp = queue.selectUp(floor,peopleCount);
            if (selectUp) {
                if (!queue.isEmptyFloorUp(floor)) {
                    state = "UP";
                    peopleIn();
                }
                close();
                eleRun("UP");
            } else {
                if (!queue.isEmptyFloorDown(floor)) {
                    state = "DOWN";
                    peopleIn();
                }
                close();
                eleRun("DOWN");
            }
        }
    }
}
