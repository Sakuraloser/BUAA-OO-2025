import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;
import com.oocourse.library3.LibraryTrace;

import java.util.ArrayList;

public class Book {

    private LibraryBookId libraryBookId;
    private ArrayList<LibraryTrace> moveTrace;
    private User owner;

    public Book(LibraryBookId libraryBookId) {
        this.libraryBookId = libraryBookId;
        this.moveTrace = new ArrayList<>();
        this.owner = null;
    }

    public LibraryBookId getId() {
        return libraryBookId;
    }

    public LibraryBookIsbn getIsbn() {
        return new LibraryBookIsbn(libraryBookId.getType(), libraryBookId.getUid());
    }

    public void move(LibraryTrace trace) {
        moveTrace.add(trace);
    }

    public ArrayList<LibraryTrace> getMoveTrace() {
        return moveTrace;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Book)) {
            return false;
        }
        Book other = (Book) obj;
        return this.libraryBookId.equals(other.libraryBookId);
    }

    @Override
    public int hashCode() {
        return libraryBookId.hashCode();
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public User getOwner() {
        return owner;
    }

}
