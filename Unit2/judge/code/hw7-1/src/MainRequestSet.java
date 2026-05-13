import com.oocourse.elevator3.Request;
import com.oocourse.elevator3.UpdateRequest;

import java.util.HashSet;

public class MainRequestSet {
    private static final HashSet<Request> mainRequestSet = new HashSet<>();
    private static boolean isOver = false;
    private static HashSet<ScheInfo> scheInfoSet = new HashSet<>();
    private static HashSet<UpdateRequest> updateRequestSet = new HashSet<>();

    public MainRequestSet() {
    }

    public synchronized boolean isEmpty() {
        return mainRequestSet.isEmpty();
    }

    public synchronized void addRequest(Request request) {
        mainRequestSet.add(request);
        notifyAll();
    }

    public synchronized Request getRequest() {
        if (mainRequestSet.isEmpty()) {
            try {
                wait(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        if (mainRequestSet.isEmpty()) {
            return null;
        }
        Request request = mainRequestSet.iterator().next();
        mainRequestSet.remove(request);
        return request;
    }

    public synchronized void addscheInfo(ScheInfo scheInfo) {
        scheInfoSet.add(scheInfo);
        notifyAll();
    }

    public synchronized HashSet<ScheInfo> getScheInfoSet() {
        return scheInfoSet;
    }

    public synchronized void addUpdataRequest(UpdateRequest request) {
        updateRequestSet.add(request);
    }

    public synchronized HashSet<UpdateRequest> getUpdateRequestSet() {
        return updateRequestSet;
    }

    public synchronized void setOver(boolean isOver) {

        this.isOver = isOver;
        notifyAll();
    }

    public synchronized boolean isOver() {
        return isOver;
    }

}
