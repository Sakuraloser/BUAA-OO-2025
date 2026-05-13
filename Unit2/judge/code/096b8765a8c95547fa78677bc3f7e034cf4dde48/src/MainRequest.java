import java.util.ArrayList;

public class MainRequest {
    private ArrayList<Person> request = new ArrayList<>();
    private boolean isEnd = false;

    public synchronized void addRequest(Person request) {
        this.request.add(request);
        notifyAll();
    }

    public synchronized Person getRequest() {
        while (request.isEmpty() && !isEnd()) {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        if (request.isEmpty()) {
            return null;
        }
        return request.remove(0);
    }

    public synchronized void setEnd() {
        isEnd = true;
        notifyAll();
    }

    public synchronized boolean isEnd() {
        return isEnd;
    }

    public synchronized boolean isEmpty() {
        return request.isEmpty();
    }

}
