package com.library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Book Model Tests")
class BookTest {

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book("Clean Code", "Robert C. Martin", "978-0132350884", 2008, "Programming");
    }

    @Test
    @DisplayName("Default constructor sets available = true")
    void defaultConstructor_setsAvailableTrue() {
        Book empty = new Book();
        assertTrue(empty.isAvailable(), "New book should be available by default");
    }

    @Test
    @DisplayName("Parameterized constructor sets all fields correctly")
    void parameterizedConstructor_setsAllFields() {
        assertEquals("Clean Code", book.getTitle());
        assertEquals("Robert C. Martin", book.getAuthor());
        assertEquals("978-0132350884", book.getIsbn());
        assertEquals(2008, book.getYear());
        assertEquals("Programming", book.getCategory());
        assertTrue(book.isAvailable());
    }

    @Test
    @DisplayName("Full constructor (from DB) sets ID and available correctly")
    void fullConstructor_setsIdAndAvailable() {
        Book dbBook = new Book(42, "Design Patterns", "GoF", "978-0201633610", 1994, "Programming", false);
        assertEquals(42, dbBook.getId());
        assertFalse(dbBook.isAvailable());
    }

    @Test
    @DisplayName("getDisplayName returns title + author")
    void getDisplayName_returnsTitleAndAuthor() {
        assertEquals("Clean Code by Robert C. Martin", book.getDisplayName());
    }

    @Test
    @DisplayName("getAvailabilityStatus returns 'Tersedia' when available")
    void getAvailabilityStatus_whenAvailable_returnsTersedia() {
        book.setAvailable(true);
        assertEquals("Tersedia", book.getAvailabilityStatus());
    }

    @Test
    @DisplayName("getAvailabilityStatus returns 'Dipinjam' when not available")
    void getAvailabilityStatus_whenUnavailable_returnsDipinjam() {
        book.setAvailable(false);
        assertEquals("Dipinjam", book.getAvailabilityStatus());
    }

    @Test
    @DisplayName("setters update field values correctly")
    void setters_updateFieldValues() {
        book.setTitle("Refactoring");
        book.setAuthor("Martin Fowler");
        book.setIsbn("978-0134757599");
        book.setYear(2018);
        book.setCategory("Software Engineering");

        assertEquals("Refactoring", book.getTitle());
        assertEquals("Martin Fowler", book.getAuthor());
        assertEquals("978-0134757599", book.getIsbn());
        assertEquals(2018, book.getYear());
        assertEquals("Software Engineering", book.getCategory());
    }

    @Test
    @DisplayName("toString includes class name and display name")
    void toString_includesClassNameAndDisplayName() {
        book.setId(1);
        String str = book.toString();
        assertTrue(str.contains("Book"));
        assertTrue(str.contains("Clean Code"));
    }

    @Test
    @DisplayName("createdAt is set on construction")
    void createdAt_isSetOnConstruction() {
        assertNotNull(book.getCreatedAt());
        assertFalse(book.getCreatedAt().isBlank());
    }
}
