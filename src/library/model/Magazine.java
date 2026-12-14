package library.model;

/**
 * INHERITANCE: Magazine is a second subclass of LibraryItem.
 * It reuses everything common and adds its own fields and its own fee rule,
 * which is what makes polymorphism visible: the same call gives a different fee.
 */
public class Magazine extends LibraryItem {

    /** A magazine may stay only 3 days; after that the fee is 10 EGP per late day. */
    public static final int LOAN_DAYS = 3;
    public static final double FEE_PER_DAY = 10.0;

    private int issueNumber;
    private String category;

    public Magazine(String id, String title, String publisher, int year, int issueNumber, String category) {
        super(id, title, publisher, year);
        setIssueNumber(issueNumber);
        setCategory(category);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = (category == null || category.trim().isEmpty()) ? "General" : category.trim();
    }

    @Override
    public int getLoanDays() {
        return LOAN_DAYS;
    }

    @Override
    public String getTypeName() {
        return "Magazine";
    }

    @Override
    public String getDetails() {
        return "MAGAZINE"
                + "\nID: " + getId()
                + "\nTitle: " + getTitle()
                + "\nPublisher: " + getAuthor()
                + "\nYear: " + getYear()
                + "\nIssue number: " + getIssueNumber()
                + "\nCategory: " + getCategory()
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
