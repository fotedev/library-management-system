package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One borrowing operation: who took which item, when it is due, when it came back.
 * A Loan holds a LibraryItem reference (not a Book or a Magazine), so it works
 * with any item type and lets the item itself decide the late fee.
 */
public class Loan {

    private final String loanId;
    private final LibraryItem item;
    private final String memberName;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(String loanId, LibraryItem item, String memberName, LocalDate borrowDate) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required.");
        }
        if (memberName == null || memberName.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name is required.");
        }
        if (borrowDate == null) {
            throw new IllegalArgumentException("Borrow date is required.");
        }
        this.loanId = loanId;
        this.item = item;
        this.memberName = memberName.trim();
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(item.getLoanDays());
    }

    public String getLoanId() {
        return loanId;
    }

    public LibraryItem getItem() {
        return item;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public void markReturned(LocalDate date) {
        if (returnDate != null) {
            throw new IllegalStateException("Loan " + loanId + " is already closed.");
        }
        if (date == null || date.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Return date cannot be before the borrow date.");
        }
        this.returnDate = date;
    }

    /** Days past the due date. Zero means on time. For an open loan it is counted up to today. */
    public int getDaysLate() {
        LocalDate end = (returnDate != null) ? returnDate : LocalDate.now();
        long late = ChronoUnit.DAYS.between(dueDate, end);
        return late > 0 ? (int) late : 0;
    }

    /**
     * POLYMORPHISM: the Loan does not contain any fee rule.
     * It asks the item, and the item's real class (Book or Magazine) answers.
     */
    public double getLateFee() {
        return item.calculateLateFee(getDaysLate());
    }

    public String getSummary() {
        StringBuilder text = new StringBuilder();
        text.append(loanId).append(" | ").append(item.getTypeName()).append(": ").append(item.getTitle());
        text.append(" | member: ").append(memberName);
        text.append(" | borrowed: ").append(borrowDate);
        text.append(" | due: ").append(dueDate);
        if (isReturned()) {
            text.append(" | returned: ").append(returnDate);
            text.append(getDaysLate() > 0
                    ? " | late by " + getDaysLate() + " day(s), fee " + getLateFee() + " EGP"
                    : " | returned on time, fee 0.0 EGP");
        } else {
            text.append(" | still out, ").append(getDaysLate()).append(" day(s) late so far");
        }
        return text.toString();
    }
}
