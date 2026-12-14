package library.service;

import library.model.LibraryItem;
import library.model.Loan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * The business logic of the library. It knows nothing about Swing, so the same
 * class can be used by the GUI and by the unit test in test/library/test.
 */
public class Library {

    // POLYMORPHISM: one list holds Books and Magazines together, through LibraryItem.
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private int loanCounter = 0;

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required.");
        }
        if (findById(item.getId()).isPresent()) {
            throw new IllegalArgumentException("An item with id " + item.getId() + " already exists.");
        }
        items.add(item);
    }

    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Optional<LibraryItem> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    public List<LibraryItem> search(String keyword) {
        String query = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (query.isEmpty()
                    || item.getTitle().toLowerCase().contains(query)
                    || item.getAuthor().toLowerCase().contains(query)
                    || item.getId().toLowerCase().contains(query)
                    || item.getTypeName().toLowerCase().contains(query)) {
                result.add(item);
            }
        }
        return result;
    }

    public Loan borrowItem(String itemId, String memberName, LocalDate borrowDate) {
        LibraryItem item = findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("No item with id " + itemId + "."));
        if (!item.isAvailable()) {
            throw new IllegalStateException("\"" + item.getTitle() + "\" is already borrowed.");
        }
        loanCounter++;
        Loan loan = new Loan("L" + String.format("%03d", loanCounter), item, memberName, borrowDate);
        item.setAvailable(false);
        item.increaseTimesBorrowed();
        loans.add(loan);
        return loan;
    }

    public Loan returnItem(String loanId, LocalDate returnDate) {
        Loan loan = findLoan(loanId)
                .orElseThrow(() -> new IllegalArgumentException("No loan with id " + loanId + "."));
        if (loan.isReturned()) {
            throw new IllegalStateException("Loan " + loanId + " is already returned.");
        }
        loan.markReturned(returnDate);
        loan.getItem().setAvailable(true);
        return loan;
    }

    public Optional<Loan> findLoan(String loanId) {
        if (loanId == null) {
            return Optional.empty();
        }
        for (Loan loan : loans) {
            if (loan.getLoanId().equalsIgnoreCase(loanId.trim())) {
                return Optional.of(loan);
            }
        }
        return Optional.empty();
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public List<Loan> getActiveLoans() {
        List<Loan> active = new ArrayList<>();
        for (Loan loan : loans) {
            if (!loan.isReturned()) {
                active.add(loan);
            }
        }
        return active;
    }

    public List<LibraryItem> getAvailableItems() {
        List<LibraryItem> available = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.isAvailable()) {
                available.add(item);
            }
        }
        return available;
    }

    /** Total late fees of everything already returned. */
    public double getTotalFeesCollected() {
        double total = 0.0;
        for (Loan loan : loans) {
            if (loan.isReturned()) {
                total += loan.getLateFee();
            }
        }
        return total;
    }

    public int getAvailableCount() {
        return getAvailableItems().size();
    }

    public int getBorrowedCount() {
        return getActiveLoans().size();
    }
}
