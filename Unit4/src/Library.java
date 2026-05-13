import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;
import com.oocourse.library3.LibraryBookIsbn.Type;
import com.oocourse.library3.LibraryBookState;
import com.oocourse.library3.LibraryCommand;
import com.oocourse.library3.LibraryTrace;
import com.oocourse.library3.annotation.Trigger;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static com.oocourse.library3.LibraryIO.PRINTER;

public class Library {

    private LocalDate date;
    private LocalDate lastOpenDate;
    private BookShelf bookShelf;
    private BookShelf hotBookShelf;
    private ReadingRoom readingRoom;
    private BorrowReturnOffice borrowReturnOffice;
    private AppointmentOffice appointmentOffice;
    private AutoQueryMachine autoQueryMachine;
    private SortSystem sortSystem;

    private HashMap<LibraryBookId, Book> bookTable;
    private HashMap<String, User> userTable;
    private HashMap<Book, LocalDate> returnTimeTable;

    public Library() {
        date = LocalDate.now();
        lastOpenDate = LocalDate.now();
        bookShelf = new BookShelf();
        hotBookShelf = new BookShelf();
        readingRoom = new ReadingRoom();
        borrowReturnOffice = new BorrowReturnOffice();
        appointmentOffice = new AppointmentOffice();
        autoQueryMachine = new AutoQueryMachine();
        bookTable = new HashMap<>();
        userTable = new HashMap<>();
        returnTimeTable = new HashMap<>();
        sortSystem = new SortSystem(date, bookShelf, hotBookShelf,
                borrowReturnOffice, appointmentOffice, readingRoom, userTable);
    }

    public User getUser(String id) {
        if (!userTable.containsKey(id)) {
            userTable.put(id, new User(id));
        }
        return userTable.get(id);
    }

    @Trigger(from = "Init", to = "BookShelf")
    public void loadBooks(Map<LibraryBookIsbn, Integer> bookList) {
        for (Map.Entry<LibraryBookIsbn, Integer> entry : bookList.entrySet()) {
            LibraryBookIsbn isbn = entry.getKey();
            int count = entry.getValue();
            for (int i = 1; i <= count; i++) {
                String copyId = Integer.toString(i);
                if (i < 10) {
                    copyId = "0" + copyId;
                }
                Book book = new Book(new LibraryBookId(isbn.getType(), isbn.getUid(), copyId));
                bookShelf.addBook(book);
                bookTable.put(book.getId(), book);
            }
        }
    }

    @Trigger(from = "BookShelf", to = "HotBookShelf")
    @Trigger(from = "BookShelf", to = "AppointmentOffice")
    @Trigger(from = "HotBookShelf", to = "AppointmentOffice")
    public void open(LocalDate date) {
        this.date = date;
        for (Map.Entry<Book, LocalDate> entry : returnTimeTable.entrySet()) {
            if (entry.getValue().isBefore(date)) {
                int overTime;
                if (!lastOpenDate.isAfter(entry.getValue())) {
                    overTime = (int) ChronoUnit.DAYS.between(entry.getValue(), date);
                } else {
                    overTime = (int) ChronoUnit.DAYS.between(lastOpenDate, date);
                }
                entry.getKey().getOwner().creditDecrease(5 * overTime);
            }
        }
        PRINTER.move(date, sortSystem.sortBooksOpen(date));
    }

    @Trigger(from = "BorrowReturnOffice", to = "BookShelf")
    @Trigger(from = "ReadingRoom", to = "BookShelf")
    public void close() {
        PRINTER.move(date, sortSystem.sortBooksClose());
        lastOpenDate = date;
    }

    public boolean hasIsbnOnShelf(LibraryBookIsbn isbn) {
        return bookShelf.hasIsbnOnShelf(isbn) || hotBookShelf.hasIsbnOnShelf(isbn);
    }

    @Trigger(from = "BookShelf", to = "User")
    @Trigger(from = "HotBookShelf", to = "User")
    public void borrowBook(String userId, LibraryBookIsbn isbn, LibraryCommand command) {
        User user = getUser(userId);
        if (this.hasIsbnOnShelf(isbn) && user.meetLimit(isbn) && user.getCredit() >= 60) {
            sortSystem.addHotBookIsbn(isbn);
            if (bookShelf.hasIsbnOnShelf(isbn)) {
                Book book = bookShelf.getBookByIsbn(isbn);
                PRINTER.accept(command, book.getId());
                bookShelf.borrowBook(user, book);
                addReturnTime(book);
                LibraryTrace trace = new LibraryTrace(
                        date, LibraryBookState.BOOKSHELF, LibraryBookState.USER);
                book.move(trace);
            } else if (hotBookShelf.hasIsbnOnShelf(isbn)) {
                Book book = hotBookShelf.getBookByIsbn(isbn);
                PRINTER.accept(command, book.getId());
                hotBookShelf.borrowBook(user, book);
                addReturnTime(book);
                LibraryTrace trace = new LibraryTrace(
                        date, LibraryBookState.HOT_BOOKSHELF, LibraryBookState.USER);
                book.move(trace);
            }
        } else {
            PRINTER.reject(command);
        }
    }

    @Trigger(from = "User", to = "BorrowReturnOffice")
    public void returnBook(String userId, LibraryBookId bookId, LibraryCommand command) {
        User user = getUser(userId);
        Book book = bookTable.get(bookId);
        if (!returnTimeTable.get(book).isBefore(date)) {
            PRINTER.accept(command, "not overdue");
            user.creditIncrease(10);
        } else {
            PRINTER.accept(command, "overdue");
        }
        borrowReturnOffice.returnBook(user, book);
        returnTimeTable.remove(book);
        LibraryTrace trace = new LibraryTrace(
                date, LibraryBookState.USER, LibraryBookState.BORROW_RETURN_OFFICE);
        book.move(trace);
    }

    public void reserveBook(String userId, LibraryBookIsbn isbn, LibraryCommand command) {
        User user = getUser(userId);
        if (appointmentOffice.isReservable(user, isbn)) {
            PRINTER.accept(command);
            appointmentOffice.reserveBook(user, isbn);
        } else {
            PRINTER.reject(command);
        }
    }

    @Trigger(from = "AppointmentOffice", to = "User")
    public void pickBook(String userId, LibraryBookIsbn isbn, LibraryCommand command) {
        User user = getUser(userId);
        if (appointmentOffice.isPickable(user, isbn)) {
            Book book = appointmentOffice.getBook(user.getId());
            PRINTER.accept(command, book.getId());
            appointmentOffice.pickBook(user, isbn);
            addReturnTime(book);
            LibraryTrace trace = new LibraryTrace(
                    date, LibraryBookState.APPOINTMENT_OFFICE, LibraryBookState.USER);
            book.move(trace);
        } else {
            PRINTER.reject(command);
        }
    }

    public void queryTrace(LibraryBookId bookId) {
        Book book = bookTable.get(bookId);
        PRINTER.info(date, book.getId(), autoQueryMachine.queryTrace(book));
    }

    @Trigger(from = "BookShelf", to = "ReadingRoom")
    @Trigger(from = "HotBookShelf", to = "ReadingRoom")
    public void readBook(String userId, LibraryBookIsbn isbn, LibraryCommand command) {
        User user = getUser(userId);
        if (this.hasIsbnOnShelf(isbn) && !readingRoom.hasReading(userId)) {
            if (bookShelf.hasIsbnOnShelf(isbn)) {
                Book book = bookShelf.getBookByIsbn(isbn);
                if (!userCanRead(user, book)) {
                    PRINTER.reject(command);
                    return;
                }
                PRINTER.accept(command, book.getId());
                readingRoom.readBook(userId, bookShelf, book);
                LibraryTrace trace = new LibraryTrace(
                        date, LibraryBookState.BOOKSHELF, LibraryBookState.READING_ROOM);
                book.move(trace);
            } else if (hotBookShelf.hasIsbnOnShelf(isbn)) {
                Book book = hotBookShelf.getBookByIsbn(isbn);
                if (!userCanRead(user, book)) {
                    PRINTER.reject(command);
                    return;
                }
                PRINTER.accept(command, book.getId());
                readingRoom.readBook(userId, hotBookShelf, book);
                LibraryTrace trace = new LibraryTrace(
                        date, LibraryBookState.HOT_BOOKSHELF, LibraryBookState.READING_ROOM);
                book.move(trace);
            }
            sortSystem.addHotBookIsbn(isbn);
        } else {
            PRINTER.reject(command);
        }
    }

    public void queryCredit(String userId, LibraryCommand command) {
        User user = getUser(userId);
        PRINTER.info(command, user.getCredit());
    }

    public boolean userCanRead(User user, Book book) {
        if (book.getIsbn().getType() == Type.A) {
            return user.getCredit() >= 40;
        }
        return user.getCredit() > 0;
    }

    @Trigger(from = "ReadingRoom", to = "BorrowReturnOffice")
    public void restoreBook(String userId, LibraryBookId bookId, LibraryCommand command) {
        Book book = bookTable.get(bookId);
        PRINTER.accept(command);
        readingRoom.removeBook(userId);
        borrowReturnOffice.addBook(book);
        User user = getUser(userId);
        user.creditIncrease(10);
        LibraryTrace trace = new LibraryTrace(
                date, LibraryBookState.READING_ROOM, LibraryBookState.BORROW_RETURN_OFFICE);
        book.move(trace);
    }

    public void addReturnTime(Book book) {
        if (book.getIsbn().getType() == Type.B) {
            returnTimeTable.put(book, date.plusDays(30));
        } else {
            returnTimeTable.put(book, date.plusDays(60));
        }
    }
}
