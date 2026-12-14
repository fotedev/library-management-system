package library;

import library.model.Book;
import library.model.Magazine;
import library.service.Library;
import library.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Font;
import java.util.Enumeration;

/**
 * Entry point. Run it with:  java -cp out library.Main
 */
public class Main {

    public static void main(String[] args) {
        setLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            Library library = new Library();
            addSampleData(library);
            new MainFrame(library).setVisible(true);
        });
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine
        }
        // A slightly larger font keeps the window readable on a projector.
        FontUIResource font = new FontUIResource("SansSerif", Font.PLAIN, 14);
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, font);
            }
        }
    }

    /**
     * A few items so the window is not empty during the demo.
     * Delete the call to this method in main() if you prefer to start empty.
     */
    private static void addSampleData(Library library) {
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin", 2008,
                "978-0132350884", "Software Engineering"));
        library.addItem(new Book("B002", "Introduction to Algorithms", "Cormen, Leiserson, Rivest, Stein",
                2009, "978-0262033848", "Computer Science"));
        library.addItem(new Book("B003", "Effective Java", "Joshua Bloch", 2018,
                "978-0134685991", "Programming"));
        library.addItem(new Magazine("M001", "National Geographic", "National Geographic Society",
                2024, 312, "Science"));
        library.addItem(new Magazine("M002", "IEEE Software", "IEEE", 2025, 7, "Technology"));
    }
}
