import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;
import com.oocourse.library3.LibraryBookState;
import com.oocourse.library3.LibraryMoveInfo;
import com.oocourse.library3.LibraryTrace;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SortSystem {

    private LocalDate date;
    private BookShelf bookShelf;
    private BookShelf hotBookShelf;
    private BorrowReturnOffice borrowReturnOffice;
    private AppointmentOffice appointmentOffice;
    private ReadingRoom readingRoom;
    private ArrayList<LibraryMoveInfo> moveInfoList;
    private ArrayList<LibraryBookIsbn> hotBookIsbnList;
    private HashMap<String, User> userTable;

    public SortSystem(LocalDate date, BookShelf bookShelf, BookShelf hotBookShelf,
                      BorrowReturnOffice borrowReturnOffice, AppointmentOffice appointmentOffice,
                      ReadingRoom readingRoom, HashMap<String, User> userTable) {
        this.date = date;
        this.bookShelf = bookShelf;
        this.hotBookShelf = hotBookShelf;
        this.borrowReturnOffice = borrowReturnOffice;
        this.appointmentOffice = appointmentOffice;
        this.moveInfoList = new ArrayList<>();
        this.readingRoom = readingRoom;
        this.hotBookIsbnList = new ArrayList<>();
        this.userTable = userTable;
    }

    public ArrayList<LibraryMoveInfo> sortBooksOpen(LocalDate date) {
        this.date = date;
        moveInfoList.clear();
        sortExceedTimeUsers();
        sortAppointmentsBooks();
        sortHotBooks();
        this.hotBookIsbnList.clear();
        return moveInfoList;
    }

    public ArrayList<LibraryMoveInfo> sortBooksClose() {
        moveInfoList.clear();
        offHotBooks();
        sortBorrowReturnBooks();
        sortReadingBooks();
        return moveInfoList;
    }

    public void shelf2Appointment(String userId, Book book, boolean isOpen) {
        bookShelf.removeBook(book);
        appointmentOffice.addBook(userId, book, date, isOpen);
        LibraryMoveInfo moveInfo = new LibraryMoveInfo(book.getId(),
                LibraryBookState.BOOKSHELF,
                LibraryBookState.APPOINTMENT_OFFICE,
                userId);
        moveInfoList.add(moveInfo);
        LibraryTrace trace = new LibraryTrace(date,
                LibraryBookState.BOOKSHELF, LibraryBookState.APPOINTMENT_OFFICE);
        book.move(trace);
    }

    public void appointment2Shelf(Book book) {
        appointmentOffice.removeBook(book);
        bookShelf.addBook(book);
        LibraryMoveInfo moveInfo = new LibraryMoveInfo(book.getId(),
                LibraryBookState.APPOINTMENT_OFFICE,
                LibraryBookState.BOOKSHELF);
        moveInfoList.add(moveInfo);
        LibraryTrace trace = new LibraryTrace(date,
                LibraryBookState.APPOINTMENT_OFFICE, LibraryBookState.BOOKSHELF);
        book.move(trace);
    }

    public void return2Shelf(Book book) {
        borrowReturnOffice.removeBook(book);
        bookShelf.addBook(book);
        LibraryMoveInfo moveInfo = new LibraryMoveInfo(book.getId(),
                LibraryBookState.BORROW_RETURN_OFFICE,
                LibraryBookState.BOOKSHELF);
        moveInfoList.add(moveInfo);
        LibraryTrace trace = new LibraryTrace(date,
                LibraryBookState.BORROW_RETURN_OFFICE, LibraryBookState.BOOKSHELF);
        book.move(trace);
    }

    public void read2Shelf(Book book) {
        readingRoom.removeBook(book);
        bookShelf.addBook(book);
        LibraryMoveInfo moveInfo = new LibraryMoveInfo(book.getId(),
                LibraryBookState.READING_ROOM,
                LibraryBookState.BOOKSHELF);
        moveInfoList.add(moveInfo);
        LibraryTrace trace = new LibraryTrace(date,
                LibraryBookState.READING_ROOM, LibraryBookState.BOOKSHELF);
        book.move(trace);
    }

    public void sortExceedTimeUsers() {
        ArrayList<String> exceedTimeUsers = appointmentOffice.getExceedTimeUsers(date);
        for (String userId : exceedTimeUsers) {
            appointment2Shelf(appointmentOffice.getBook(userId));
            userTable.get(userId).creditDecrease(15);
        }
    }

    public void sortAppointmentsBooks() {
        HashMap<String, Book> finishedBooks = dealAppointments();
        for (Map.Entry<String, Book> entry : finishedBooks.entrySet()) {
            shelf2Appointment(entry.getKey(), entry.getValue(), true);
        }
    }

    public void sortHotBooks() {
        for (LibraryBookIsbn isbn : hotBookIsbnList) {
            if (bookShelf.hasIsbnOnShelf(isbn)) {
                for (Book book : bookShelf.getBooksByIsbn(isbn)) {
                    hotBookShelf.addBook(book);
                    LibraryMoveInfo moveInfo = new LibraryMoveInfo(book.getId(),
                            LibraryBookState.BOOKSHELF,
                            LibraryBookState.HOT_BOOKSHELF);
                    moveInfoList.add(moveInfo);
                    LibraryTrace trace = new LibraryTrace(date,
                            LibraryBookState.BOOKSHELF, LibraryBookState.HOT_BOOKSHELF);
                    book.move(trace);
                }
                bookShelf.removeIsbn(isbn);
            }
        }
    }

    public void offHotBooks() {
        for (Book book : hotBookShelf.getAllBooks()) {
            bookShelf.addBook(book);
            LibraryMoveInfo moveInfo = new LibraryMoveInfo(book.getId(),
                    LibraryBookState.HOT_BOOKSHELF,
                    LibraryBookState.BOOKSHELF);
            moveInfoList.add(moveInfo);
            LibraryTrace trace = new LibraryTrace(date,
                    LibraryBookState.HOT_BOOKSHELF, LibraryBookState.BOOKSHELF);
            book.move(trace);
        }
        hotBookShelf.removeAllBooks();
    }

    public void sortBorrowReturnBooks() {
        HashMap<LibraryBookId, Book> returnBooks = borrowReturnOffice.getReturnBooks();
        for (Map.Entry<LibraryBookId, Book> entry : returnBooks.entrySet()) {
            return2Shelf(entry.getValue());
        }
    }

    public void sortReadingBooks() {
        HashMap<String, Book> unrestoredBooks = readingRoom.unrestoredBooks();
        for (String userId : unrestoredBooks.keySet()) {
            userTable.get(userId).creditDecrease(10);
            read2Shelf(unrestoredBooks.get(userId));
        }
    }

    public HashMap<String, Book> dealAppointments() {
        HashMap<String, LibraryBookIsbn> appointments = appointmentOffice.getAppointmentMap();
        HashMap<String, Book> finishedBooks = new HashMap<>();
        for (Map.Entry<String, LibraryBookIsbn> entry : appointments.entrySet()) {
            if (bookShelf.containsBookType(entry.getValue())) {
                Book book = bookShelf.getBookByIsbn(entry.getValue());
                bookShelf.removeBook(book);
                finishedBooks.put(entry.getKey(), book);
            }
        }
        return finishedBooks;
    }

    public void addHotBookIsbn(LibraryBookIsbn isbn) {
        if (!hotBookIsbnList.contains(isbn)) {
            hotBookIsbnList.add(isbn);
        }
    }
}
