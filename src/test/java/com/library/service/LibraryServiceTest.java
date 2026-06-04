package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.LoanDAO;
import com.library.dao.MemberDAO;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.observer.LibraryObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LibraryService Tests")
class LibraryServiceTest {

    @Mock
    private BookDAO bookDAO;

    @Mock
    private MemberDAO memberDAO;

    @Mock
    private LoanDAO loanDAO;

    @Mock
    private LibraryObserver observer;

    // We manually construct LibraryService and inject mocks via reflection
    private LibraryService service;

    @BeforeEach
    void setUp() throws Exception {
        service = new LibraryService();
        // Inject mocks via reflection (fields are private final)
        injectField("bookDAO", bookDAO);
        injectField("memberDAO", memberDAO);
        injectField("loanDAO", loanDAO);
        service.addObserver(observer);
    }

    private void injectField(String fieldName, Object mock) throws Exception {
        var field = LibraryService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(service, mock);
    }

    // ================== BOOK TESTS ==================

    @Test
    @DisplayName("getAllBooks delegates to bookDAO.findAll()")
    void getAllBooks_delegatesToDAO() {
        List<Book> books = List.of(
            new Book("Clean Code", "Martin", "isbn1", 2008, "Programming"),
            new Book("Design Patterns", "GoF", "isbn2", 1994, "Programming")
        );
        when(bookDAO.findAll()).thenReturn(books);

        List<Book> result = service.getAllBooks();

        assertEquals(2, result.size());
        verify(bookDAO).findAll();
    }

    @Test
    @DisplayName("searchBooks delegates to bookDAO.search(keyword)")
    void searchBooks_delegatesToDAO() {
        String keyword = "Clean";
        when(bookDAO.search(keyword)).thenReturn(List.of(new Book("Clean Code", "Martin", "isbn", 2008, "Prog")));

        List<Book> result = service.searchBooks(keyword);

        assertEquals(1, result.size());
        verify(bookDAO).search(keyword);
    }

    @Test
    @DisplayName("addBook saves book and notifies observers")
    void addBook_savesAndNotifies() {
        Book book = new Book("Test Book", "Author", "isbn-999", 2020, "Test");

        service.addBook(book);

        verify(bookDAO).save(book);
        verify(observer).onDataChanged(eq("BOOK_ADDED"), contains("Test Book"));
    }

    @Test
    @DisplayName("updateBook updates book and notifies observers")
    void updateBook_updatesAndNotifies() {
        Book book = new Book(1, "Updated Title", "Author", "isbn", 2020, "Cat", true);

        service.updateBook(book);

        verify(bookDAO).update(book);
        verify(observer).onDataChanged(eq("BOOK_UPDATED"), contains("Updated Title"));
    }

    @Test
    @DisplayName("deleteBook deletes by ID and notifies observers")
    void deleteBook_deletesAndNotifies() {
        when(bookDAO.findById(1)).thenReturn(Optional.of(new Book(1, "Clean Code", "Martin", "isbn", 2008, "Prog", true)));

        service.deleteBook(1);

        verify(bookDAO).delete(1);
        verify(observer).onDataChanged(eq("BOOK_DELETED"), contains("Clean Code"));
    }

    // ================== MEMBER TESTS ==================

    @Test
    @DisplayName("getAllMembers delegates to memberDAO.findAll()")
    void getAllMembers_delegatesToDAO() {
        List<Member> members = List.of(
            new Member("Budi", "budi@test.com", "081", Member.MemberType.STUDENT)
        );
        when(memberDAO.findAll()).thenReturn(members);

        assertEquals(1, service.getAllMembers().size());
        verify(memberDAO).findAll();
    }

    @Test
    @DisplayName("addMember saves member and notifies observers")
    void addMember_savesAndNotifies() {
        Member member = new Member("Ani", "ani@test.com", "082", Member.MemberType.TEACHER);

        service.addMember(member);

        verify(memberDAO).save(member);
        verify(observer).onDataChanged(eq("MEMBER_ADDED"), contains("Ani"));
    }

    @Test
    @DisplayName("updateMember updates member and notifies observers")
    void updateMember_updatesAndNotifies() {
        Member member = new Member(2, "Citra", "citra@test.com", "083", Member.MemberType.PUBLIC);

        service.updateMember(member);

        verify(memberDAO).update(member);
        verify(observer).onDataChanged(eq("MEMBER_UPDATED"), contains("Citra"));
    }

    @Test
    @DisplayName("deleteMember deletes by ID and notifies observers")
    void deleteMember_deletesAndNotifies() {
        service.deleteMember(3);

        verify(memberDAO).delete(3);
        verify(observer).onDataChanged(eq("MEMBER_DELETED"), anyString());
    }

    // ================== LOAN / BORROW / RETURN TESTS ==================

    @Test
    @DisplayName("borrowBook succeeds when book is available")
    void borrowBook_whenAvailable_succeeds() {
        Book book = new Book(1, "Clean Code", "Martin", "isbn", 2008, "Prog", true);
        when(bookDAO.findById(1)).thenReturn(Optional.of(book));

        String result = service.borrowBook(1, 2);

        assertTrue(result.startsWith("Berhasil"));
        verify(loanDAO).save(any(Loan.class));
        verify(bookDAO).update(book);
        assertFalse(book.isAvailable());
        verify(observer).onDataChanged(eq("BOOK_BORROWED"), anyString());
    }

    @Test
    @DisplayName("borrowBook fails when book not found")
    void borrowBook_whenBookNotFound_returnsError() {
        when(bookDAO.findById(99)).thenReturn(Optional.empty());

        String result = service.borrowBook(99, 1);

        assertEquals("Buku tidak ditemukan.", result);
        verify(loanDAO, never()).save(any());
    }

    @Test
    @DisplayName("borrowBook fails when book is already borrowed")
    void borrowBook_whenNotAvailable_returnsError() {
        Book book = new Book(1, "Clean Code", "Martin", "isbn", 2008, "Prog", false);
        when(bookDAO.findById(1)).thenReturn(Optional.of(book));

        String result = service.borrowBook(1, 2);

        assertEquals("Buku sedang dipinjam.", result);
        verify(loanDAO, never()).save(any());
    }

    @Test
    @DisplayName("returnBook succeeds for active loan")
    void returnBook_whenActiveLoan_succeeds() {
        Loan loan = new Loan(1, 1, 2, LocalDate.now().minusDays(3),
                LocalDate.now().plusDays(4), null, Loan.LoanStatus.ACTIVE);
        Book book = new Book(1, "Clean Code", "Martin", "isbn", 2008, "Prog", false);

        when(loanDAO.findById(1)).thenReturn(Optional.of(loan));
        when(bookDAO.findById(1)).thenReturn(Optional.of(book));

        String result = service.returnBook(1);

        assertEquals("Buku berhasil dikembalikan!", result);
        assertEquals(Loan.LoanStatus.RETURNED, loan.getStatus());
        assertNotNull(loan.getReturnDate());
        assertTrue(book.isAvailable());
        verify(loanDAO).update(loan);
        verify(bookDAO).update(book);
        verify(observer).onDataChanged(eq("BOOK_RETURNED"), anyString());
    }

    @Test
    @DisplayName("returnBook fails when loan not found")
    void returnBook_whenLoanNotFound_returnsError() {
        when(loanDAO.findById(99)).thenReturn(Optional.empty());

        String result = service.returnBook(99);

        assertEquals("Data peminjaman tidak ditemukan.", result);
        verify(loanDAO, never()).update(any());
    }

    @Test
    @DisplayName("returnBook fails when already returned")
    void returnBook_whenAlreadyReturned_returnsError() {
        Loan loan = new Loan(1, 1, 2, LocalDate.now().minusDays(5),
                LocalDate.now().minusDays(2), LocalDate.now().minusDays(1), Loan.LoanStatus.RETURNED);
        when(loanDAO.findById(1)).thenReturn(Optional.of(loan));

        String result = service.returnBook(1);

        assertEquals("Buku sudah dikembalikan sebelumnya.", result);
        verify(loanDAO, never()).update(any());
    }

    // ================== STATS TESTS ==================

    @Test
    @DisplayName("countBooks returns size of all books")
    void countBooks_returnsSizeOfAllBooks() {
        when(bookDAO.findAll()).thenReturn(List.of(new Book(), new Book(), new Book()));

        assertEquals(3, service.countBooks());
    }

    @Test
    @DisplayName("countMembers returns size of all members")
    void countMembers_returnsSizeOfAllMembers() {
        when(memberDAO.findAll()).thenReturn(List.of(new Member(), new Member()));

        assertEquals(2, service.countMembers());
    }

    @Test
    @DisplayName("countActiveLoans returns only ACTIVE loans")
    void countActiveLoans_returnsOnlyActive() {
        Loan active1 = new Loan(); active1.setStatus(Loan.LoanStatus.ACTIVE);
        Loan active2 = new Loan(); active2.setStatus(Loan.LoanStatus.ACTIVE);
        Loan returned = new Loan(); returned.setStatus(Loan.LoanStatus.RETURNED);

        when(loanDAO.findAll()).thenReturn(Arrays.asList(active1, active2, returned));

        assertEquals(2, service.countActiveLoans());
    }

    // ================== OBSERVER TESTS ==================

    @Test
    @DisplayName("addObserver and removeObserver work correctly")
    void observer_addAndRemove() {
        LibraryObserver obs2 = mock(LibraryObserver.class);
        service.addObserver(obs2);

        Book book = new Book("X", "Y", "z", 2020, "Cat");
        service.addBook(book);
        verify(obs2).onDataChanged(eq("BOOK_ADDED"), anyString());

        service.removeObserver(obs2);
        service.addBook(book);
        // obs2 should NOT be called again after removal
        verify(obs2, times(1)).onDataChanged(anyString(), anyString());
    }
}
