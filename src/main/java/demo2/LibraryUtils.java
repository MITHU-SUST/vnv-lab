package demo2;

public class LibraryUtils {
    public static int countAvailableBooks(Library library) {
        int count = 0;
        for (Book book : library.books) {
            if (!book.isBorrowed()) {
                count++;
            }
        }
        return count;
    }
}
