import java.io.*;
import java.util.*;

/**
 * Library Management System
 * A console application for managing books and book issues.
 */
public class LibraryManagementSystem {
    private static final String BOOK_FILE = "books.txt";
    private static final String ISSUE_FILE = "issues.txt";
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<Integer, Book> books = new LinkedHashMap<>();
    private static final Map<Integer, Issue> issues = new LinkedHashMap<>();
    private static int nextIssueId = 1;

    static class Book {
        int id;
        String title;
        String author;
        int totalCopies;
        int availableCopies;

        Book(int id, String title, String author, int totalCopies, int availableCopies) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.totalCopies = totalCopies;
            this.availableCopies = availableCopies;
        }
    }

    static class Issue {
        int issueId;
        int bookId;
        String studentName;
        String status;

        Issue(int issueId, int bookId, String studentName, String status) {
            this.issueId = issueId;
            this.bookId = bookId;
            this.studentName = studentName;
            this.status = status;
        }
    }

    public static void main(String[] args) {
        loadBooks();
        loadIssues();

        System.out.println("=================================");
        System.out.println("      LIBRARY MANAGEMENT SYSTEM");
        System.out.println("=================================");

        while (true) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> addBook();
                case 2 -> viewBooks();
                case 3 -> searchBook();
                case 4 -> issueBook();
                case 5 -> returnBook();
                case 6 -> viewIssuedBooks();
                case 7 -> removeBook();
                case 0 -> {
                    saveBooks();
                    saveIssues();
                    System.out.println("Data saved. Thank you for using the library system!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n------------- MENU -------------");
        System.out.println("1. Add book");
        System.out.println("2. View all books");
        System.out.println("3. Search book");
        System.out.println("4. Issue book");
        System.out.println("5. Return book");
        System.out.println("6. View issued books");
        System.out.println("7. Remove book");
        System.out.println("0. Save and exit");
        System.out.println("--------------------------------");
    }

    private static void addBook() {
        int id = readPositiveInt("Enter book ID: ");
        if (books.containsKey(id)) {
            System.out.println("A book with this ID already exists.");
            return;
        }

        String title = readText("Enter book title: ");
        String author = readText("Enter author name: ");
        int copies = readPositiveInt("Enter number of copies: ");

        books.put(id, new Book(id, title, author, copies, copies));
        saveBooks();
        System.out.println("Book added successfully.");
    }

    private static void viewBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available in the library.");
            return;
        }

        System.out.printf("%-8s %-28s %-22s %-10s %-10s%n",
                "ID", "TITLE", "AUTHOR", "TOTAL", "AVAILABLE");
        System.out.println("-------------------------------------------------------------------------------");
        for (Book book : books.values()) {
            printBook(book);
        }
    }

    private static void searchBook() {
        System.out.println("1. Search by book ID");
        System.out.println("2. Search by title");
        int choice = readInt("Choose search method: ");

        if (choice == 1) {
            int id = readPositiveInt("Enter book ID: ");
            Book book = books.get(id);
            if (book == null) System.out.println("Book not found.");
            else printBook(book);
        } else if (choice == 2) {
            String query = readText("Enter title keyword: ").toLowerCase();
            boolean found = false;
            for (Book book : books.values()) {
                if (book.title.toLowerCase().contains(query)) {
                    printBook(book);
                    found = true;
                }
            }
            if (!found) System.out.println("No matching books found.");
        } else {
            System.out.println("Invalid search option.");
        }
    }

    private static void issueBook() {
        int bookId = readPositiveInt("Enter book ID to issue: ");
        Book book = books.get(bookId);

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        if (book.availableCopies == 0) {
            System.out.println("No copies are currently available.");
            return;
        }

        String studentName = readText("Enter student name: ");
        int issueId = nextIssueId++;
        issues.put(issueId, new Issue(issueId, bookId, studentName, "ISSUED"));
        book.availableCopies--;

        saveBooks();
        saveIssues();
        System.out.println("Book issued successfully. Issue ID: " + issueId);
    }

    private static void returnBook() {
        int issueId = readPositiveInt("Enter issue ID: ");
        Issue issue = issues.get(issueId);

        if (issue == null || !issue.status.equals("ISSUED")) {
            System.out.println("Active issue record not found.");
            return;
        }

        Book book = books.get(issue.bookId);
        if (book != null && book.availableCopies < book.totalCopies) {
            book.availableCopies++;
        }
        issue.status = "RETURNED";

        saveBooks();
        saveIssues();
        System.out.println("Book returned successfully.");
    }

    private static void viewIssuedBooks() {
        boolean found = false;
        System.out.printf("%-10s %-10s %-28s %-15s%n",
                "ISSUE ID", "BOOK ID", "STUDENT", "STATUS");
        System.out.println("----------------------------------------------------------------");

        for (Issue issue : issues.values()) {
            if (issue.status.equals("ISSUED")) {
                System.out.printf("%-10d %-10d %-28s %-15s%n",
                        issue.issueId, issue.bookId, issue.studentName, issue.status);
                found = true;
            }
        }

        if (!found) System.out.println("There are no currently issued books.");
    }

    private static void removeBook() {
        int id = readPositiveInt("Enter book ID to remove: ");
        Book book = books.get(id);

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        for (Issue issue : issues.values()) {
            if (issue.bookId == id && issue.status.equals("ISSUED")) {
                System.out.println("Cannot remove this book because a copy is currently issued.");
                return;
            }
        }

        books.remove(id);
        saveBooks();
        System.out.println("Book removed successfully.");
    }

    private static void printBook(Book book) {
        System.out.printf("%-8d %-28s %-22s %-10d %-10d%n",
                book.id, book.title, book.author,
                book.totalCopies, book.availableCopies);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Please enter a number greater than zero.");
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty() && !value.contains("|")) return value;
            System.out.println("Enter non-empty text without the | character.");
        }
    }

    private static void loadBooks() {
        File file = new File(BOOK_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|", 5);
                if (p.length == 5) {
                    try {
                        Book book = new Book(Integer.parseInt(p[0]), p[1], p[2],
                                Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                        books.put(book.id, book);
                    } catch (NumberFormatException ignored) {
                        // Skip invalid record.
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load books: " + e.getMessage());
        }
    }

    private static void loadIssues() {
        File file = new File(ISSUE_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|", 4);
                if (p.length == 4) {
                    try {
                        Issue issue = new Issue(Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                                p[2], p[3]);
                        issues.put(issue.issueId, issue);
                        nextIssueId = Math.max(nextIssueId, issue.issueId + 1);
                    } catch (NumberFormatException ignored) {
                        // Skip invalid record.
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load issue records: " + e.getMessage());
        }
    }

    private static void saveBooks() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOK_FILE))) {
            for (Book book : books.values()) {
                writer.println(book.id + "|" + book.title + "|" + book.author + "|"
                        + book.totalCopies + "|" + book.availableCopies);
            }
        } catch (IOException e) {
            System.out.println("Could not save books: " + e.getMessage());
        }
    }

    private static void saveIssues() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ISSUE_FILE))) {
            for (Issue issue : issues.values()) {
                writer.println(issue.issueId + "|" + issue.bookId + "|"
                        + issue.studentName + "|" + issue.status);
            }
        } catch (IOException e) {
            System.out.println("Could not save issue records: " + e.getMessage());
        }
    }
}
