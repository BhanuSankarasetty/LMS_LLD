import java.util.*;

interface Book {
    String getTitle();
    String getAuthor();
    String getBookType();
    int getISBN();
}

interface RegularBook extends Book {}
interface ReferenceBook extends Book {}

interface BorrowPolicy {
    boolean canBorrow(User user, List<Book> borrowedBooks);
    boolean isBookAllowed(Book book);
}

abstract class AbstractBook implements Book {
    private final String title, author, bookType;
    private final int ISBN;

    AbstractBook(String title, String author, String bookType, int ISBN) {
        this.title = title;
        this.author = author;
        this.bookType = bookType;
        this.ISBN = ISBN;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getBookType() { return bookType; }
    public int getISBN() { return ISBN; }

    @Override
    public String toString() {
        return String.format("%s (%s) - ISBN: %d", title, author, ISBN);
    }
}

class StoryBook extends AbstractBook implements RegularBook {
    StoryBook(String title, String author, int ISBN) {
        super(title, author, "StoryBook", ISBN);
    }
}

class ScienceFiction extends AbstractBook implements RegularBook {
    ScienceFiction(String title, String author, int ISBN) {
        super(title, author, "ScienceFiction", ISBN);
    }
}

class AutoBiography extends AbstractBook implements RegularBook {
    AutoBiography(String title, String author, int ISBN) {
        super(title, author, "AutoBiography", ISBN);
    }
}

class SubjectBook extends AbstractBook implements ReferenceBook {
    SubjectBook(String title, String author, int ISBN) {
        super(title, author, "SubjectBook", ISBN);
    }
}


interface User {
    void requestBorrow(Book book);
    void returnBook(Book book);
    String getUserType();
    String getName();
}

abstract class Borrower implements User {
    private final String name;
    private final String userID;
    protected String userType;
    protected Librarian librarian;

    Borrower(String name, String userID) {
        this.name = name;
        this.userID = userID;
    }

    public void setLibrarian(Librarian librarian) {
        this.librarian = librarian;
    }

    public String getName() { return name; }
    public String getUserType() { return userType; }

    @Override
    public String toString() {
        return userType + " (" + name + ")";
    }
}

class Student extends Borrower {
    Student(String name, String userID) {
        super(name, userID);
        this.userType = "Student";
    }

    @Override
    public void requestBorrow(Book book) {
        if (librarian.borrowBook(this, book)) {
            System.out.println(userType + " borrowed: " + book);
        }
    }

    @Override
    public void returnBook(Book book) {
        if (librarian.returnBook(this, book)) {
            System.out.println(userType + " returned: " + book);
        }
    }
}

class Teacher extends Borrower {
    Teacher(String name, String userID) {
        super(name, userID);
        this.userType = "Teacher";
    }

    @Override
    public void requestBorrow(Book book) {
        if (librarian.borrowBook(this, book)) {
            System.out.println(userType + " borrowed: " + book);
        }
    }

    @Override
    public void returnBook(Book book) {
        if (librarian.returnBook(this, book)) {
            System.out.println(userType + " returned: " + book);
        }
    }
}


class DefaultBorrowPolicy implements BorrowPolicy {
    @Override
    public boolean canBorrow(User user, List<Book> borrowedBooks) {
        int limit = switch (user.getUserType()) {
            case "Student" -> 5;
            case "Teacher" -> 10;
            default -> 0;
        };
        return borrowedBooks.size() < limit;
    }

    @Override
    public boolean isBookAllowed(Book book) {
        return !(book instanceof ReferenceBook);
    }
}


class Library {
    protected List<Book> books = new ArrayList<>();
    protected Map<User, List<Book>> borrowedBooks = new HashMap<>();
}

class Manager extends Library {
    public void addBook(Book book) {
        books.add(book);
    }

    public boolean removeBook(Book book) {
        return books.remove(book);
    }

    public List<Book> getBooks() {
        return books;
    }

    public void listBooks() {
        System.out.println("\n Library Books:");
        if (books.isEmpty()) System.out.println("No books available.");
        else books.forEach(System.out::println);
    }
}

class Librarian extends Library {
    private final BorrowPolicy policy;

    Librarian(List<Book> books, BorrowPolicy policy) {
        this.books = books;
        this.policy = policy;
    }

    public boolean borrowBook(User user, Book book) {
        if (!policy.isBookAllowed(book)) {
            System.out.println("Reference books cannot be borrowed: " + book);
            return false;
        }

        List<Book> borrowed = borrowedBooks.computeIfAbsent(user, k -> new ArrayList<>());
        if (!policy.canBorrow(user, borrowed)) {
            System.out.println("Borrow limit reached for " + user);
            return false;
        }

        if (!books.contains(book)) {
            System.out.println("Book not available in library: " + book);
            return false;
        }

        books.remove(book);
        borrowed.add(book);
        return true;
    }

    public boolean returnBook(User user, Book book) {
        if (borrowedBooks.containsKey(user) && borrowedBooks.get(user).remove(book)) {
            books.add(book);
            return true;
        }
        System.out.println("Return failed, book not found under " + user);
        return false;
    }
}


public class LMS {
    public static void main(String[] args) {
        // Manager adds books
        Manager manager = new Manager();
        manager.addBook(new StoryBook("The Alchemist", "Paulo Coelho", 101));
        manager.addBook(new ScienceFiction("Dune", "Frank Herbert", 102));
        manager.addBook(new SubjectBook("Physics Fundamentals", "Resnick & Halliday", 103));

        // Librarian setup
        BorrowPolicy policy = new DefaultBorrowPolicy();
        Librarian librarian = new Librarian(manager.getBooks(), policy);

        // Users
        Student s1 = new Student("Bhanu", "S001");
        Teacher t1 = new Teacher("Dr. Rao", "T001");

        s1.setLibrarian(librarian);
        t1.setLibrarian(librarian);

        // Borrow and return sequence
        s1.requestBorrow(manager.getBooks().get(0));
        t1.requestBorrow(manager.getBooks().get(1));
        s1.returnBook(new StoryBook("The Alchemist", "Paulo Coelho", 101));
        t1.returnBook(new ScienceFiction("Dune", "Frank Herbert", 102));

        // Display library status
        manager.listBooks();
    }
}
