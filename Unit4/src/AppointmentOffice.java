import com.oocourse.library3.LibraryBookIsbn;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

public class AppointmentOffice {

    private HashMap<String, Book> bookMap;
    private HashMap<String, LibraryBookIsbn> appointmentMap;
    private HashMap<String, LocalDate> deadlineMap;

    public AppointmentOffice() {
        bookMap = new HashMap<>();
        appointmentMap = new HashMap<>();
        deadlineMap = new HashMap<>();
    }

    public HashMap<String, LibraryBookIsbn> getAppointmentMap() {
        return appointmentMap;
    }

    public Book getBook(String userId) {
        return bookMap.get(userId);
    }

    public void addBook(String userId, Book book, LocalDate date, boolean isOpen) {
        bookMap.put(userId, book);
        appointmentMap.remove(userId);
        if (isOpen) {
            deadlineMap.put(userId, date.plusDays(4));
        } else {
            deadlineMap.put(userId, date.plusDays(5));
        }
    }

    public void removeBook(Book book) {
        for (String userId : bookMap.keySet()) {
            if (bookMap.get(userId).equals(book)) {
                bookMap.remove(userId);
                deadlineMap.remove(userId);
                break;
            }
        }
    }

    public void addAppointment(User user, LibraryBookIsbn isbn) {
        appointmentMap.put(user.getId(), isbn);
    }

    public boolean isReservable(User user, LibraryBookIsbn isbn) {
        return user.meetLimit(isbn) && user.getCredit() >= 100 &&
                !(appointmentMap.containsKey(user.getId()) || bookMap.containsKey(user.getId()));
    }

    public void reserveBook(User user, LibraryBookIsbn isbn) {
        addAppointment(user, isbn);
    }

    public boolean isPickable(User user, LibraryBookIsbn isbn) {
        Book book = bookMap.get(user.getId());
        return user.meetLimit(isbn) && book != null && book.getIsbn().equals(isbn);
    }

    public void pickBook(User user, LibraryBookIsbn isbn) {
        if (isPickable(user, isbn)) {
            Book book = bookMap.get(user.getId());
            user.addBook(book);
            book.setOwner(user);
            bookMap.remove(user.getId());
            deadlineMap.remove(user.getId());
        }
    }

    public ArrayList<String> getExceedTimeUsers(LocalDate date) {
        ArrayList<String> exceedTimeUsers = new ArrayList<>();
        for (String userId : deadlineMap.keySet()) {
            if (deadlineMap.get(userId).isBefore(date)) {
                exceedTimeUsers.add(userId);
            }
        }
        return exceedTimeUsers;
    }

    public void getOrderedBook() {}
}
