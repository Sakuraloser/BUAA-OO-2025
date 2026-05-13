import com.oocourse.library3.LibraryBookId;

import java.util.HashMap;

public class BorrowReturnOffice {
    private HashMap<LibraryBookId, Book> bookMap;

    public BorrowReturnOffice() {
        bookMap = new HashMap<>();
    }

    public HashMap<LibraryBookId, Book> getReturnBooks() {
        HashMap<LibraryBookId, Book> returnBooks = new HashMap<>();
        for (Book book : bookMap.values()) {
            returnBooks.put(book.getId(), book);
        }
        return returnBooks;
    }

    public void addBook(Book book) {
        bookMap.put(book.getId(), book);
    }

    public void removeBook(Book book) {
        bookMap.remove(book.getId());
    }

    public void returnBook(User user, Book book) {
        this.addBook(book);
        user.removeBook(book);
    }

}
