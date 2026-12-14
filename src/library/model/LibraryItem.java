package library.model;

/**
 * ABSTRACTION.
 *
 * LibraryItem is the abstract idea of "something the library lends".
 * It decides WHAT every item must be able to do (getDetails(), calculateLateFee(int))
 * but not HOW: each concrete item writes its own version of those two methods.
 * Because the class is abstract it can never be instantiated on its own,
 * so nobody can create an item without a real type (Book or Magazine).
 */
public abstract class LibraryItem {

    // ENCAPSULATION: all data is private. The outside world only reaches it
    // through the getters and setters below, and the setters validate.
    private String id;
    private String title;
    private String author;
    private int year;
    private boolean available;
    private int timesBorrowed;

    protected LibraryItem(String id, String title, String author, int year) {
        setId(id);
        setTitle(title);
        setAuthor(author);
        setYear(year);
        this.available = true;
        this.timesBorrowed = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Item id cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author / publisher cannot be empty.");
        }
        this.author = author.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (year < 1000 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 1000 and 2100.");
        }
        this.year = year;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getTimesBorrowed() {
        return timesBorrowed;
    }

    public void increaseTimesBorrowed() {
        this.timesBorrowed++;
    }

    /** Every item describes itself in its own words. Implemented by Book and Magazine. */
    public abstract String getDetails();

    /**
     * Every item has its own late-fee rule. This is the method the assignment calls
     * calculatelatefee(int daysLate); in Java it is written in camelCase.
     */
    public abstract double calculateLateFee(int daysLate);

    /** How many days the item may stay with the member before it becomes late. */
    public abstract int getLoanDays();

    /** Short type name used by the user interface ("Book" or "Magazine"). */
    public abstract String getTypeName();

    /** POLYMORPHISM in action: this one call runs the right version for the real object. */
    @Override
    public String toString() {
        return getTypeName() + ": " + title + " (" + id + ")";
    }
}
