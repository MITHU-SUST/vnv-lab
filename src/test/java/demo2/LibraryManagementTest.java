package demo2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LibraryManagementTest {
    private Library library;
    private Member member;
    private Book book;

    @BeforeEach
    public void setUp() {
        library = new Library();
        member = new Member("Alice");
        book = new Book("1984", "Orwell");
        library.registerMember(member);
        library.addBook(book);
    }

    // ============== BOOK TESTS ==============

    /**
     * TEST 1: Borrowing a Book
     * Test that calling the borrow() method on a book changes its state to "borrowed."
     * Ensure the isBorrowed() method returns true after borrowing.
     */
    @Test
    public void testBorrowingABook() {
        // Arrange: Book starts as not borrowed
        assertFalse(book.isBorrowed(), "Book should not be borrowed initially");

        // Act: Borrow the book
        book.borrow();

        // Assert: Book should now be borrowed
        assertTrue(book.isBorrowed(), "Book should be borrowed after calling borrow()");
    }

    /**
     * TEST 2: Borrowing an Already Borrowed Book
     * Test that if you try to borrow a book that is already borrowed,
     * an IllegalStateException is thrown.
     */
    @Test
    public void testBorrowingAnAlreadyBorrowedBook() {
        // Arrange: Borrow the book first
        book.borrow();
        assertTrue(book.isBorrowed(), "Setup: Book should be borrowed");

        // Act & Assert: Attempting to borrow again should throw exception
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> book.borrow(),
                "Should throw IllegalStateException when borrowing an already borrowed book"
        );
        assertEquals("Book already borrowed", exception.getMessage());
    }

    /**
     * TEST 3: Returning a Book
     * Test that calling the returnBook() method on a borrowed book changes its state
     * to "not borrowed." After returning, isBorrowed() should return false.
     */
    @Test
    public void testReturningABook() {
        // Arrange: Borrow the book first
        book.borrow();
        assertTrue(book.isBorrowed(), "Setup: Book should be borrowed");

        // Act: Return the book
        book.returnBook();

        // Assert: Book should no longer be borrowed
        assertFalse(book.isBorrowed(), "Book should not be borrowed after returning");
    }

    /**
     * TEST 4: Returning a Book That Was Not Borrowed
     * Test that calling returnBook() on a book that hasn't been borrowed
     * throws an IllegalStateException.
     */
    @Test
    public void testReturningABookThatWasNotBorrowed() {
        // Arrange: Book is not borrowed
        assertFalse(book.isBorrowed(), "Setup: Book should not be borrowed");

        // Act & Assert: Attempting to return should throw exception
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> book.returnBook(),
                "Should throw IllegalStateException when returning a book that wasn't borrowed"
        );
        assertEquals("Book was not borrowed", exception.getMessage());
    }

    // ============== MEMBER TESTS ==============

    /**
     * TEST 5: Member Borrowing Limit
     * Test that a Member can successfully borrow books up to the limit of 3.
     * The getBorrowedBooks() method should correctly track the number of borrowed books.
     */
    @Test
    public void testMemberBorrowingLimit() {
        // Assert: Member starts with 0 borrowed books
        assertEquals(0, member.getBorrowedBooks(), "Member should start with 0 borrowed books");

        // Act: Borrow first book
        member.borrowBook();
        assertEquals(1, member.getBorrowedBooks(), "Member should have 1 borrowed book");

        // Act: Borrow second book
        member.borrowBook();
        assertEquals(2, member.getBorrowedBooks(), "Member should have 2 borrowed books");

        // Act: Borrow third book
        member.borrowBook();
        assertEquals(3, member.getBorrowedBooks(), "Member should have 3 borrowed books");
    }

    /**
     * TEST 6: Exceeding Borrow Limit
     * Test that if a member tries to borrow a fourth book,
     * an IllegalStateException is thrown indicating the limit has been reached.
     */
    @Test
    public void testExceedingBorrowLimit() {
        // Arrange: Borrow maximum allowed books (3)
        member.borrowBook();
        member.borrowBook();
        member.borrowBook();
        assertEquals(3, member.getBorrowedBooks(), "Setup: Member should have 3 borrowed books");

        // Act & Assert: Attempting to borrow a 4th book should throw exception
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> member.borrowBook(),
                "Should throw IllegalStateException when exceeding borrow limit"
        );
        assertEquals("Cannot borrow more than 3 books", exception.getMessage());
    }

    /**
     * TEST 7: Returning a Book by Member
     * Test that a member who has borrowed books can return a book,
     * reducing the count of borrowed books by one.
     */
    @Test
    public void testReturningABookByMember() {
        // Arrange: Borrow some books
        member.borrowBook();
        member.borrowBook();
        member.borrowBook();
        assertEquals(3, member.getBorrowedBooks(), "Setup: Member should have 3 borrowed books");

        // Act: Return a book
        member.returnBook();

        // Assert: Borrowed count should decrease
        assertEquals(2, member.getBorrowedBooks(), "Member should have 2 borrowed books after returning one");

        // Act: Return another book
        member.returnBook();

        // Assert: Borrowed count should decrease again
        assertEquals(1, member.getBorrowedBooks(), "Member should have 1 borrowed book after returning another");
    }

    /**
     * TEST 8: Returning a Book When Member Has None Borrowed
     * Test that if a member with zero borrowed books tries to return a book,
     * an IllegalStateException is thrown.
     */
    @Test
    public void testReturningABookWhenMemberHasNoneBorrowed() {
        // Arrange: Member has no borrowed books
        assertEquals(0, member.getBorrowedBooks(), "Setup: Member should have 0 borrowed books");

        // Act & Assert: Attempting to return should throw exception
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> member.returnBook(),
                "Should throw IllegalStateException when returning with no books borrowed"
        );
        assertEquals("No books to return", exception.getMessage());
    }

    // ============== LIBRARY TESTS ==============

    /**
     * TEST 9: Finding a Book in the Library
     * Test that the findBook(String title) method returns the correct Book object
     * when the title matches (case-insensitive), and returns null if no book is found.
     */
    @Test
    public void testFindingABookInTheLibrary() {
        // Arrange: Add multiple books
        Book book2 = new Book("To Kill a Mockingbird", "Harper Lee");
        Book book3 = new Book("The Great Gatsby", "F. Scott Fitzgerald");
        library.addBook(book2);
        library.addBook(book3);

        // Act & Assert: Find existing book with exact case
        Book foundBook = library.findBook("1984");
        assertNotNull(foundBook, "Book should be found");
        assertEquals("1984", foundBook.getTitle());
        assertEquals("Orwell", foundBook.getAuthor());

        // Act & Assert: Find existing book with different case
        Book foundBookCaseInsensitive = library.findBook("TO KILL A MOCKINGBIRD");
        assertNotNull(foundBookCaseInsensitive, "Book should be found (case-insensitive)");
        assertEquals("To Kill a Mockingbird", foundBookCaseInsensitive.getTitle());

        // Act & Assert: Try to find non-existent book
        Book notFoundBook = library.findBook("NonExistentBook");
        assertNull(notFoundBook, "Non-existent book should return null");
    }

    /**
     * TEST 10: Checking Book Availability in Library
     * Test that isBookAvailable(String title) returns true if the book exists
     * and is not borrowed, and returns false if the book does not exist
     * or is currently borrowed.
     */
    @Test
    public void testCheckingBookAvailabilityInLibrary() {
        // Arrange: Book is in library and not borrowed
        assertTrue(library.isBookAvailable("1984"), "Book should be available");

        // Arrange: Borrow the book
        book.borrow();

        // Act & Assert: Book should not be available when borrowed
        assertFalse(library.isBookAvailable("1984"), "Book should not be available when borrowed");

        // Arrange: Return the book
        book.returnBook();

        // Act & Assert: Book should be available again
        assertTrue(library.isBookAvailable("1984"), "Book should be available after returning");

        // Act & Assert: Non-existent book should not be available
        assertFalse(library.isBookAvailable("NonExistentBook"), "Non-existent book should not be available");
    }

    /**
     * TEST 11: Counting Available Books Using LibraryUtils
     * Test that the method countAvailableBooks(Library library) accurately counts
     * the number of books that are not currently borrowed.
     */
    @Test
    public void testCountingAvailableBooksUsingLibraryUtils() {
        // Arrange: Add more books to the library
        Book book2 = new Book("To Kill a Mockingbird", "Harper Lee");
        Book book3 = new Book("The Great Gatsby", "F. Scott Fitzgerald");
        Book book4 = new Book("Pride and Prejudice", "Jane Austen");
        library.addBook(book2);
        library.addBook(book3);
        library.addBook(book4);

        // Act & Assert: All 4 books should be available initially
        assertEquals(4, LibraryUtils.countAvailableBooks(library), "All 4 books should be available");

        // Arrange: Borrow first book
        book.borrow();

        // Act & Assert: 3 books should be available
        assertEquals(3, LibraryUtils.countAvailableBooks(library), "3 books should be available after borrowing 1");

        // Arrange: Borrow second book
        book2.borrow();

        // Act & Assert: 2 books should be available
        assertEquals(2, LibraryUtils.countAvailableBooks(library), "2 books should be available after borrowing 2");

        // Arrange: Return first book
        book.returnBook();

        // Act & Assert: 3 books should be available again
        assertEquals(3, LibraryUtils.countAvailableBooks(library), "3 books should be available after returning 1");

        // Arrange: Borrow all remaining available books
        book.borrow();
        book3.borrow();
        book4.borrow();

        // Act & Assert: Only non-borrowed book should be counted
        assertEquals(0, LibraryUtils.countAvailableBooks(library), "0 books should be available when all are borrowed");
    }
}
