import java.util.HashMap;

public class ReadingRoom {

    private HashMap<String, Book> bookTable;

    public ReadingRoom() {
        bookTable = new HashMap<>();
    }

    public void addBook(String userId, Book book) {
        bookTable.put(userId, book);
    }

    public void removeBook(String userId) {
        bookTable.remove(userId);
    }

    public void removeBook(Book book) {
        bookTable.values().remove(book);
    }

    public boolean hasReading(String userId) {
        return bookTable.containsKey(userId);
    }

    public void readBook(String userId, BookShelf bookShelf, Book book) {
        addBook(userId, book);
        bookShelf.removeBook(book);
    }

    public HashMap<String, Book> unrestoredBooks() {
        HashMap<String, Book> unrestored = new HashMap<>();
        for (String userId : bookTable.keySet()) {
            unrestored.put(userId, bookTable.get(userId));
        }
        return unrestored;
    }
}
