import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;
import com.oocourse.library3.LibraryCloseCmd;
import com.oocourse.library3.LibraryCommand;
import com.oocourse.library3.LibraryOpenCmd;
import com.oocourse.library3.LibraryReqCmd;
import com.oocourse.library3.LibraryQcsCmd;

import java.time.LocalDate;
import java.util.Map;

import static com.oocourse.library3.LibraryIO.SCANNER;

public class Scheduler {
    private Library library;

    public Scheduler(Library library) {
        this.library = library;
        libraryInit();
    }

    public void libraryInit() {
        Map<LibraryBookIsbn, Integer> bookList = SCANNER.getInventory();
        library.loadBooks(bookList);
    }

    public void run() {
        while (true) {
            LibraryCommand command = SCANNER.nextCommand();
            if (command == null) {
                break;
            }
            LocalDate today = command.getDate();
            if (command instanceof LibraryOpenCmd) {
                library.open(today);
            } else if (command instanceof LibraryCloseCmd) {
                library.close();
            } else if (command instanceof LibraryQcsCmd) {
                String studentId = ((LibraryQcsCmd) command).getStudentId();
                library.queryCredit(studentId, command);
            } else {
                LibraryReqCmd req = (LibraryReqCmd) command;
                dealReq(req);
            }
        }
    }

    public void dealReq(LibraryReqCmd req) {
        LibraryReqCmd.Type type = req.getType();
        String studentId = req.getStudentId();
        LibraryBookId bookId;
        LibraryBookIsbn isbn;
        switch (type) {
            case QUERIED:
                bookId = req.getBookId();
                library.queryTrace(bookId);
                break;
            case BORROWED:
                isbn = req.getBookIsbn();
                library.borrowBook(studentId, isbn, req);
                break;
            case RETURNED:
                bookId = req.getBookId();
                library.returnBook(studentId, bookId, req);
                break;
            case ORDERED:
                isbn = req.getBookIsbn();
                library.reserveBook(studentId, isbn, req);
                break;
            case PICKED:
                isbn = req.getBookIsbn();
                library.pickBook(studentId, isbn, req);
                break;
            case READ:
                isbn = req.getBookIsbn();
                library.readBook(studentId, isbn, req);
                break;
            case RESTORED:
                bookId = req.getBookId();
                library.restoreBook(studentId, bookId, req);
                break;
            default:
                break;
        }
    }
}
