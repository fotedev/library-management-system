package library.test;

import library.model.Book;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Magazine;
import library.service.Library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A plain Java test (no JUnit, so it runs anywhere) that exercises the model and
 * the service: add a book, borrow it, return it late, and check the fee.
 * Run with:  java -cp out library.test.LibraryTest
 */
public class LibraryTest {

    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        testAddAndFind();
        testDuplicateIdIsRejected();
        testBorrowMarksItemUnavailable();
        testBorrowingTwiceIsRejected();
        testOnTimeReturnHasNoFee();
        testBookLateFee();
        testMagazineLateFee();
        testPolymorphismThroughLibraryItemReference();
        testEncapsulationRejectsBadData();
        testTotalFeesCollected();
        testReturningTwiceIsRejected();

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println("PASSED: " + passed + "    FAILED: " + failures.size());
        for (String failure : failures) {
            System.out.println("  FAILED -> " + failure);
        }
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------- the tests

    private static void testAddAndFind() {
        Library library = new Library();
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008, "111", "SE"));
        checkEquals("add + findById returns the book", true, library.findById("B001").isPresent());
        checkEquals("findById is case insensitive", "Clean Code",
                library.findById("b001").map(LibraryItem::getTitle).orElse(""));
        checkEquals("new item starts available", true, library.findById("B001").get().isAvailable());
    }

    private static void testDuplicateIdIsRejected() {
        Library library = new Library();
        library.addItem(new Book("B001", "First", "A", 2000, "", ""));
        String message = null;
        try {
            library.addItem(new Book("B001", "Second", "B", 2001, "", ""));
        } catch (IllegalArgumentException ex) {
            message = ex.getMessage();
        }
        check("duplicate id is rejected", message != null && message.contains("already exists"));
    }

    private static void testBorrowMarksItemUnavailable() {
        Library library = new Library();
        Book book = new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", "");
        library.addItem(book);
        LocalDate borrowDate = LocalDate.of(2026, 1, 1);
        Loan loan = library.borrowItem("B001", "Ahmed", borrowDate);

        checkEquals("borrow makes the item unavailable", false, book.isAvailable());
        checkEquals("due date is borrow date + loan days", LocalDate.of(2026, 1, 15), loan.getDueDate());
        checkEquals("times borrowed is counted", 1, book.getTimesBorrowed());
        checkEquals("one active loan", 1, library.getActiveLoans().size());
    }

    private static void testBorrowingTwiceIsRejected() {
        Library library = new Library();
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", ""));
        library.borrowItem("B001", "Ahmed", LocalDate.of(2026, 1, 1));
        String message = null;
        try {
            library.borrowItem("B001", "Sara", LocalDate.of(2026, 1, 2));
        } catch (IllegalStateException ex) {
            message = ex.getMessage();
        }
        check("borrowing an item that is already out is rejected",
                message != null && message.contains("already borrowed"));
    }

    private static void testOnTimeReturnHasNoFee() {
        Library library = new Library();
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", ""));
        Loan loan = library.borrowItem("B001", "Ahmed", LocalDate.of(2026, 1, 1));
        Loan closed = library.returnItem(loan.getLoanId(), LocalDate.of(2026, 1, 10));

        checkEquals("returned on time -> 0 days late", 0, closed.getDaysLate());
        checkEquals("returned on time -> fee 0", 0.0, closed.getLateFee());
        checkEquals("returning makes the item available again", true, library.findById("B001").get().isAvailable());
    }

    private static void testBookLateFee() {
        Library library = new Library();
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", ""));
        Loan loan = library.borrowItem("B001", "Ahmed", LocalDate.of(2026, 1, 1));   // due 15/01
        Loan closed = library.returnItem(loan.getLoanId(), LocalDate.of(2026, 1, 20)); // 5 days late

        checkEquals("book 5 days late -> 5 days", 5, closed.getDaysLate());
        checkEquals("book 5 days late -> 25.0 EGP", 25.0, closed.getLateFee());
    }

    private static void testMagazineLateFee() {
        Library library = new Library();
        library.addItem(new Magazine("M001", "IEEE Software", "IEEE", 2025, 7, "Technology"));
        Loan loan = library.borrowItem("M001", "Ahmed", LocalDate.of(2026, 1, 1));    // due 04/01
        Loan closed = library.returnItem(loan.getLoanId(), LocalDate.of(2026, 1, 9)); // 5 days late

        checkEquals("magazine 5 days late -> 5 days", 5, closed.getDaysLate());
        checkEquals("magazine 5 days late -> 50.0 EGP", 50.0, closed.getLateFee());
    }

    private static void testPolymorphismThroughLibraryItemReference() {
        List<LibraryItem> items = Arrays.asList(
                new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", ""),
                new Magazine("M001", "IEEE Software", "IEEE", 2025, 7, "Technology"));

        // The same call on the same reference type gives two different answers,
        // because the real object decides.
        double bookFee = items.get(0).calculateLateFee(3);
        double magazineFee = items.get(1).calculateLateFee(3);
        checkEquals("book fee for 3 late days", 15.0, bookFee);
        checkEquals("magazine fee for 3 late days", 30.0, magazineFee);
        check("the two subclasses really answer differently", bookFee != magazineFee);
        check("getDetails() is overridden by Book",
                items.get(0).getDetails().startsWith("BOOK"));
        check("getDetails() is overridden by Magazine",
                items.get(1).getDetails().startsWith("MAGAZINE"));
        checkEquals("loan days differ per type", 14, items.get(0).getLoanDays());
        checkEquals("magazine loan days", 3, items.get(1).getLoanDays());
    }

    private static void testEncapsulationRejectsBadData() {
        Book book = new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", "");

        boolean titleRejected = false;
        try {
            book.setTitle("   ");
        } catch (IllegalArgumentException ex) {
            titleRejected = true;
        }
        check("empty title is rejected by the setter", titleRejected);

        boolean yearRejected = false;
        try {
            book.setYear(3000);
        } catch (IllegalArgumentException ex) {
            yearRejected = true;
        }
        check("impossible year is rejected by the setter", yearRejected);

        book.setTitle("  Clean Code 2nd edition  ");
        checkEquals("setter trims the value", "Clean Code 2nd edition", book.getTitle());
        checkEquals("empty optional field becomes N/A", "N/A", book.getIsbn());
    }

    private static void testTotalFeesCollected() {
        Library library = new Library();
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", ""));
        library.addItem(new Magazine("M001", "IEEE Software", "IEEE", 2025, 7, "Technology"));
        Loan bookLoan = library.borrowItem("B001", "Ahmed", LocalDate.of(2026, 1, 1));
        Loan magazineLoan = library.borrowItem("M001", "Sara", LocalDate.of(2026, 1, 1));
        library.returnItem(bookLoan.getLoanId(), LocalDate.of(2026, 1, 20));      // 5 days -> 25
        library.returnItem(magazineLoan.getLoanId(), LocalDate.of(2026, 1, 9));   // 5 days -> 50
        checkEquals("total fees collected", 75.0, library.getTotalFeesCollected());
    }

    private static void testReturningTwiceIsRejected() {
        Library library = new Library();
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008, "", ""));
        Loan loan = library.borrowItem("B001", "Ahmed", LocalDate.of(2026, 1, 1));
        library.returnItem(loan.getLoanId(), LocalDate.of(2026, 1, 5));
        String message = null;
        try {
            library.returnItem(loan.getLoanId(), LocalDate.of(2026, 1, 6));
        } catch (IllegalStateException ex) {
            message = ex.getMessage();
        }
        check("returning the same loan twice is rejected",
                message != null && message.contains("already returned"));
    }

    // ------------------------------------------------------------ assertions

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("ok    " + name);
        } else {
            failures.add(name);
            System.out.println("FAIL  " + name);
        }
    }

    private static void checkEquals(String name, Object expected, Object actual) {
        boolean same = (expected == null) ? actual == null : expected.equals(actual);
        if (same) {
            passed++;
            System.out.println("ok    " + name);
        } else {
            failures.add(name + " (expected " + expected + ", got " + actual + ")");
            System.out.println("FAIL  " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
