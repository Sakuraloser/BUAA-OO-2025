import com.oocourse.library3.LibraryBookIsbn;

import java.util.HashMap;

public class User {
    private String id;
    private int credit;
    private HashMap<LibraryBookIsbn, Book> bookMap;

    public User(String id) {
        this.id = id;
        this.credit = 100;
        this.bookMap = new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public int getCredit() {
        return credit;
    }

    public void addBook(Book book) {
        bookMap.put(book.getIsbn(), book);
    }

    public void removeBook(Book book) {
        bookMap.remove(book.getIsbn());
    }

    public boolean meetLimit(LibraryBookIsbn isbn) {
        if (isbn.getType() == LibraryBookIsbn.Type.A) {
            return false;
        } else if (isbn.getType() == LibraryBookIsbn.Type.B) {
            boolean hasB = false;
            for (Book b : bookMap.values()) {
                if (b.getIsbn().getType() == LibraryBookIsbn.Type.B) {
                    hasB = true;
                    break;
                }
            }
            return !hasB;
        } else if (isbn.getType() == LibraryBookIsbn.Type.C) {
            return !bookMap.containsKey(isbn);
        }
        return false;
    }

    public void creditIncrease(int amount) {
        credit = Math.min(credit + amount, 180);
    }

    public void creditDecrease(int amount) {
        credit = Math.max(credit - amount, 0);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public void orderNewBook() {
        return;
    }
}
