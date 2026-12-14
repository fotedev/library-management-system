package library.model;

/**
 * INHERITANCE: Book IS-A LibraryItem, so it inherits id, title, author, year,
 * availability and every getter/setter, and it must supply the abstract methods.
 */
public class Book extends LibraryItem {

    /** A book may stay 14 days; after that the fee is 5 EGP per late day. */
    public static final int LOAN_DAYS = 14;
    public static final double FEE_PER_DAY = 5.0;

    private String isbn;
    private String genre;

    public Book(String id, String title, String author, int year, String isbn, String genre) {
        super(id, title, author, year);   // the parent class builds the common part
        setIsbn(isbn);
        setGenre(genre);
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = (isbn == null || isbn.trim().isEmpty()) ? "N/A" : isbn.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = (genre == null || genre.trim().isEmpty()) ? "General" : genre.trim();
    }

    @Override
    public int getLoanDays() {
        return LOAN_DAYS;
    }

    @Override
    public String getTypeName() {
        return "Book";
    }

    @Override
    public String getDetails() {
        return "BOOK"
                + "\nID: " + getId()
                + "\nTitle: " + getTitle()
                + "\nAuthor: " + getAuthor()
                + "\nYear: " + getYear()
                + "\nISBN: " + getIsbn()
                + "\nGenre: " + getGenre()
                + "\nStatus: " + (isAvailable() ? "Available" : "Borrowed")
                + "\nTimes borrowed: " + getTimesBorrowed()
                + "\nLoan period: " + getLoanDays() + " days"
                + "\nLate fee: " + FEE_PER_DAY + " EGP per late day";
    }

    @Override
    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * FEE_PER_DAY;
    }
}
