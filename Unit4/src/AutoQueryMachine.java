import java.util.ArrayList;
import com.oocourse.library3.LibraryTrace;

public class AutoQueryMachine {

    public AutoQueryMachine() {}

    public ArrayList<LibraryTrace> queryTrace(Book book) {
        return book.getMoveTrace();
    }
}
