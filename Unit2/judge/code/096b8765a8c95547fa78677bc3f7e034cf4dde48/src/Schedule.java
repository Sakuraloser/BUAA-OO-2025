import java.util.ArrayList;

public class Schedule extends Thread {
    private MainRequest mainRequestTable;
    private ArrayList<RequestTable> requestTables;

    public Schedule(MainRequest mainRequestTable, ArrayList<RequestTable> requestTables) {
        this.mainRequestTable = mainRequestTable;
        this.requestTables = requestTables;
    }

    @Override
    public void run() {
        while (true) {
            if (mainRequestTable.isEmpty() && mainRequestTable.isEnd()) {
                for (RequestTable requestTable : requestTables) {
                    requestTable.setEnd();
                }
                break;
            }
            Person person = mainRequestTable.getRequest();
            if (person == null) {
                continue;
            }
            int eleId = person.getEleId();
            requestTables.get(eleId - 1).addRequest(person);
        }
    }
}
