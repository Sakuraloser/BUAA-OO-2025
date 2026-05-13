import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;

import java.util.ArrayList;
import java.util.HashMap;

public class BookShelf {

    private HashMap<LibraryBookId, Book> bookMap;
    private HashMap<LibraryBookIsbn, ArrayList<Book>> isbnBookMap;

    public BookShelf() {
        bookMap = new HashMap<>();
        isbnBookMap = new HashMap<>();
    }

    public void addBook(Book book) {
        bookMap.put(book.getId(), book);
        LibraryBookIsbn isbn = book.getIsbn();
        if (!isbnBookMap.containsKey(isbn)) {
            isbnBookMap.put(isbn, new ArrayList<>());
        }
        isbnBookMap.get(isbn).add(book);
    }

    public void removeBook(Book book) {
        bookMap.remove(book.getId());
        LibraryBookIsbn isbn = book.getIsbn();
        isbnBookMap.get(isbn).remove(book);
    }

    public void removeIsbn(LibraryBookIsbn isbn) {
        for (Book book : isbnBookMap.get(isbn)) {
            bookMap.remove(book.getId());
        }
        isbnBookMap.remove(isbn);
    }

    public ArrayList<Book> getBooksByIsbn(LibraryBookIsbn isbn) {
        return isbnBookMap.get(isbn);
    }

    public ArrayList<Book> getAllBooks() {
        return new ArrayList<>(bookMap.values());
    }

    public void removeAllBooks() {
        bookMap.clear();
        isbnBookMap.clear();
    }

    public void borrowBook(User user, Book book) {
        user.addBook(book);
        removeBook(book);
        book.setOwner(user);
    }

    public boolean containsBookType(LibraryBookIsbn isbn) {
        return isbnBookMap.containsKey(isbn) && !isbnBookMap.get(isbn).isEmpty();
    }

    public Book getBookByIsbn(LibraryBookIsbn isbn) {
        return isbnBookMap.get(isbn).get(0);
    }

    public boolean hasIsbnOnShelf(LibraryBookIsbn isbn) {
        return isbnBookMap.containsKey(isbn) && !isbnBookMap.get(isbn).isEmpty();
    }
}
