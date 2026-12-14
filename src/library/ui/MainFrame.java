package library.ui;

import library.model.Book;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Magazine;
import library.service.Library;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * The Swing window. It only talks to the Library service, never to the data directly,
 * and it works with LibraryItem references everywhere, so it handles Books and
 * Magazines without knowing which one it has (POLYMORPHISM).
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Library library;

    private final DefaultListModel<LibraryItem> listModel = new DefaultListModel<>();
    private final JList<LibraryItem> itemList = new JList<>(listModel);
    private final JTextArea detailsArea = new JTextArea();
    private final JTextField searchField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");

    public MainFrame(Library library) {
        super("Library Management System  -  OOP Project 2027");
        this.library = library;
        buildUi();
        refresh();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setMinimumSize(new Dimension(860, 520));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ UI

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.add(new JLabel("Search (title / author / id):"));
        bar.add(searchField);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> applyFilter());
        bar.add(searchButton);

        JButton showAllButton = new JButton("Show all");
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            applyFilter();
        });
        bar.add(showAllButton);

        searchField.addActionListener(e -> applyFilter());   // Enter key also searches
        return bar;
    }

    private JComponent buildCenter() {
        // POLYMORPHISM through a UI component: the JList is declared on LibraryItem,
        // and the renderer draws whatever the real object turns out to be.
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setFont(itemList.getFont().deriveFont(14f));
        itemList.setCellRenderer(new ItemRenderer());
        itemList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetailsFor(itemList.getSelectedValue());
            }
        });

        JScrollPane listScroll = new JScrollPane(itemList);
        listScroll.setBorder(new TitledBorder("Library items"));

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        detailsArea.setMargin(new Insets(8, 8, 8, 8));
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(new TitledBorder("Item details"));
        detailsScroll.setPreferredSize(new Dimension(380, 300));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, detailsScroll);
        split.setResizeWeight(0.6);
        split.setDividerLocation(560);
        return split;
    }

    private JComponent buildBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout(6, 6));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton addBook = new JButton("Add Book");
        addBook.addActionListener(e -> addBook());
        JButton addMagazine = new JButton("Add Magazine");
        addMagazine.addActionListener(e -> addMagazine());
        JButton borrow = new JButton("Borrow");
        borrow.addActionListener(e -> borrowItem());
        JButton returnButton = new JButton("Return");
        returnButton.addActionListener(e -> returnItem());
        JButton loans = new JButton("All loans");
        loans.addActionListener(e -> showLoans());

        buttons.add(addBook);
        buttons.add(addMagazine);
        buttons.add(borrow);
        buttons.add(returnButton);
        buttons.add(loans);

        statusLabel.setBorder(new EmptyBorder(2, 8, 4, 8));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(statusLabel, BorderLayout.SOUTH);
        return bottom;
    }

    /** The renderer receives a LibraryItem, so it can only use the common methods. */
    private static class ItemRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            LibraryItem item = (LibraryItem) value;
            String state = item.isAvailable() ? "available" : "borrowed";
            setText(item.getTypeName() + "  |  " + item.getTitle() + "  |  " + state);
            return this;
        }
    }

    // -------------------------------------------------------------- actions

    private void addBook() {
        JTextField idField = new JTextField(nextId("B"), 12);
        JTextField titleField = new JTextField(20);
        JTextField authorField = new JTextField(20);
        JTextField yearField = new JTextField(String.valueOf(LocalDate.now().getYear()), 12);
        JTextField isbnField = new JTextField(16);
        JTextField genreField = new JTextField(16);

        JPanel form = form("Enter the book data",
                new String[]{"ID:", "Title:", "Author:", "Year:", "ISBN (optional):", "Genre (optional):"},
                new JComponent[]{idField, titleField, authorField, yearField, isbnField, genreField});

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Book",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Book book = new Book(idField.getText(), titleField.getText(), authorField.getText(),
                        parseYear(yearField.getText()), isbnField.getText(), genreField.getText());
                library.addItem(book);
                refresh();
                selectItem(book.getId());
                info("Book added successfully.\n\n" + book.getDetails());
                return;
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        }
    }

    private void addMagazine() {
        JTextField idField = new JTextField(nextId("M"), 12);
        JTextField titleField = new JTextField(20);
        JTextField publisherField = new JTextField(20);
        JTextField yearField = new JTextField(String.valueOf(LocalDate.now().getYear()), 12);
        JTextField issueField = new JTextField(12);
        JTextField categoryField = new JTextField(16);

        JPanel form = form("Enter the magazine data",
                new String[]{"ID:", "Title:", "Publisher:", "Year:", "Issue number:", "Category (optional):"},
                new JComponent[]{idField, titleField, publisherField, yearField, issueField, categoryField});

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Magazine",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Magazine magazine = new Magazine(idField.getText(), titleField.getText(),
                        publisherField.getText(), parseYear(yearField.getText()),
                        parseIssue(issueField.getText()), categoryField.getText());
                library.addItem(magazine);
                refresh();
                selectItem(magazine.getId());
                info("Magazine added successfully.\n\n" + magazine.getDetails());
                return;
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        }
    }

    private void borrowItem() {
        List<LibraryItem> available = library.getAvailableItems();
        if (available.isEmpty()) {
            info("There is no available item to borrow right now.");
            return;
        }

        JComboBox<LibraryItem> itemBox = new JComboBox<>(available.toArray(new LibraryItem[0]));
        itemBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                LibraryItem item = (LibraryItem) value;
                setText(item.getTypeName() + " | " + item.getTitle() + " | loan " + item.getLoanDays() + " days");
                return this;
            }
        });

        JTextField memberField = new JTextField(18);
        JTextField dateField = new JTextField(LocalDate.now().format(DISPLAY_DATE), 12);

        JPanel form = form("Choose the item and the member",
                new String[]{"Item:", "Member name:", "Borrow date (dd/MM/yyyy):"},
                new JComponent[]{itemBox, memberField, dateField});

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Borrow an item",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                LibraryItem item = (LibraryItem) itemBox.getSelectedItem();
                LocalDate borrowDate = parseDate(dateField.getText());
                Loan loan = library.borrowItem(item.getId(), memberField.getText(), borrowDate);
                refresh();
                selectItem(item.getId());
                info("Loan created: " + loan.getLoanId()
                        + "\nItem: " + loan.getItem().getTitle()
                        + "\nMember: " + loan.getMemberName()
                        + "\nBorrow date: " + loan.getBorrowDate().format(DISPLAY_DATE)
                        + "\nDue date: " + loan.getDueDate().format(DISPLAY_DATE)
                        + "\nLate fee after the due date: "
                        + loan.getItem().calculateLateFee(1) + " EGP per day");
                return;
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        }
    }

    private void returnItem() {
        List<Loan> active = library.getActiveLoans();
        if (active.isEmpty()) {
            info("There are no active loans to return.");
            return;
        }

        JComboBox<Loan> loanBox = new JComboBox<>(active.toArray(new Loan[0]));
        loanBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Loan loan = (Loan) value;
                setText(loan.getLoanId() + " | " + loan.getItem().getTitle()
                        + " | " + loan.getMemberName() + " | due " + loan.getDueDate().format(DISPLAY_DATE));
                return this;
            }
        });

        JTextField dateField = new JTextField(LocalDate.now().format(DISPLAY_DATE), 12);

        JPanel form = form("Choose the loan and the return date",
                new String[]{"Active loan:", "Return date (dd/MM/yyyy):"},
                new JComponent[]{loanBox, dateField});

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Return an item",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Loan chosen = (Loan) loanBox.getSelectedItem();
                LocalDate returnDate = parseDate(dateField.getText());
                Loan closed = library.returnItem(chosen.getLoanId(), returnDate);
                refresh();
                selectItem(closed.getItem().getId());
                int daysLate = closed.getDaysLate();
                double fee = closed.getLateFee();
                if (daysLate == 0) {
                    info("Item returned on time.\nNo late fee.\n\n" + closed.getItem().getTitle());
                } else {
                    info("Item returned late.\n\nDays late: " + daysLate
                            + "\nFee per late day: " + closed.getItem().calculateLateFee(1) + " EGP"
                            + "\nTotal late fee: " + money(fee) + " EGP");
                }
                return;
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        }
    }

    private void showLoans() {
        List<Loan> all = library.getLoans();
        if (all.isEmpty()) {
            info("No loans have been recorded yet.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Loan loan : all) {
            text.append(loan.getSummary()).append('\n');
        }
        text.append('\n').append("Active loans: ").append(library.getBorrowedCount());
        text.append('\n').append("Fees collected so far: ").append(money(library.getTotalFeesCollected())).append(" EGP");

        JTextArea area = new JTextArea(text.toString(), 14, 70);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "All loans",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // -------------------------------------------------------------- helpers

    private void refresh() {
        applyFilter();
        statusLabel.setText("Items: " + library.getItems().size()
                + "    |    Available: " + library.getAvailableCount()
                + "    |    Borrowed: " + library.getBorrowedCount()
                + "    |    Late fees collected: " + money(library.getTotalFeesCollected()) + " EGP");
    }

    private void applyFilter() {
        LibraryItem selected = itemList.getSelectedValue();
        listModel.clear();
        for (LibraryItem item : library.search(searchField.getText())) {
            listModel.addElement(item);
        }
        if (selected != null) {
            selectItem(selected.getId());
        }
        if (itemList.getSelectedIndex() < 0 && !listModel.isEmpty()) {
            itemList.setSelectedIndex(0);
        }
        if (listModel.isEmpty()) {
            detailsArea.setText("No item matches the search.");
        }
    }

    private void selectItem(String id) {
        for (int i = 0; i < listModel.size(); i++) {
            if (listModel.get(i).getId().equalsIgnoreCase(id)) {
                itemList.setSelectedIndex(i);
                itemList.ensureIndexIsVisible(i);
                return;
            }
        }
    }

    /** Uses getDetails() through a LibraryItem reference: the real class decides the text. */
    private void showDetailsFor(LibraryItem item) {
        if (item == null) {
            detailsArea.setText("");
            detailsArea.setCaretPosition(0);
            return;
        }
        StringBuilder text = new StringBuilder(item.getDetails());
        for (Loan loan : library.getLoans()) {
            if (!loan.isReturned() && loan.getItem().getId().equalsIgnoreCase(item.getId())) {
                text.append("\n\nBorrowed by: ").append(loan.getMemberName());
                text.append("\nLoan id: ").append(loan.getLoanId());
                text.append("\nDue date: ").append(loan.getDueDate().format(DISPLAY_DATE));
                text.append("\nDays late so far: ").append(loan.getDaysLate());
                text.append("\nFee if returned today: ").append(money(loan.getLateFee())).append(" EGP");
            }
        }
        detailsArea.setText(text.toString());
        detailsArea.setCaretPosition(0);
    }

    private JPanel form(String title, String[] labels, JComponent[] fields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(8, 10, 4, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        JLabel header = new JLabel(title);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        panel.add(header, c);
        c.gridwidth = 1;

        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0;
            c.gridy = i + 1;
            panel.add(new JLabel(labels[i]), c);
            c.gridx = 1;
            c.gridy = i + 1;
            panel.add(fields[i], c);
        }
        return panel;
    }

    private String nextId(String prefix) {
        int max = 0;
        for (LibraryItem item : library.getItems()) {
            String id = item.getId().toUpperCase();
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // ids that do not follow the pattern are simply skipped
                }
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    private int parseYear(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Year must be a number, for example 2024.");
        }
    }

    private int parseIssue(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Issue number must be a number, for example 12.");
        }
    }

    private LocalDate parseDate(String text) {
        String value = text == null ? "" : text.trim();
        try {
            return LocalDate.parse(value, DISPLAY_DATE);
        } catch (DateTimeParseException first) {
            try {
                return LocalDate.parse(value);           // also accept yyyy-mm-dd
            } catch (DateTimeParseException second) {
                throw new IllegalArgumentException("Date must look like 13/12/2026 or 2026-12-13.");
            }
        }
    }

    private String money(double value) {
        return String.format("%.1f", value);
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Library", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
