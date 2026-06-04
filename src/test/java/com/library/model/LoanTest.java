package com.library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Loan Model Tests")
class LoanTest {

    private Loan loan;

    @BeforeEach
    void setUp() {
        loan = new Loan(1, 2);
    }

    @Test
    @DisplayName("Default constructor sets status ACTIVE and dueDate 7 days ahead")
    void defaultConstructor_setsActiveAndDueDate() {
        Loan empty = new Loan();
        assertEquals(Loan.LoanStatus.ACTIVE, empty.getStatus());
        assertEquals(LocalDate.now().plusDays(7), empty.getDueDate());
        assertEquals(LocalDate.now(), empty.getLoanDate());
    }

    @Test
    @DisplayName("Constructor with bookId+memberId sets IDs and defaults")
    void constructor_withIds_setsIdsAndDefaults() {
        assertEquals(1, loan.getBookId());
        assertEquals(2, loan.getMemberId());
        assertEquals(Loan.LoanStatus.ACTIVE, loan.getStatus());
        assertNull(loan.getReturnDate());
    }

    @Test
    @DisplayName("Full constructor sets all fields")
    void fullConstructor_setsAllFields() {
        LocalDate loanDate = LocalDate.of(2024, 1, 1);
        LocalDate dueDate = LocalDate.of(2024, 1, 8);
        LocalDate returnDate = LocalDate.of(2024, 1, 6);

        Loan fullLoan = new Loan(10, 3, 4, loanDate, dueDate, returnDate, Loan.LoanStatus.RETURNED);
        assertEquals(10, fullLoan.getId());
        assertEquals(3, fullLoan.getBookId());
        assertEquals(4, fullLoan.getMemberId());
        assertEquals(loanDate, fullLoan.getLoanDate());
        assertEquals(dueDate, fullLoan.getDueDate());
        assertEquals(returnDate, fullLoan.getReturnDate());
        assertEquals(Loan.LoanStatus.RETURNED, fullLoan.getStatus());
    }

    @Test
    @DisplayName("isOverdue returns false when status is ACTIVE and not past dueDate")
    void isOverdue_activeAndNotPastDue_returnsFalse() {
        loan.setDueDate(LocalDate.now().plusDays(3));
        assertFalse(loan.isOverdue());
    }

    @Test
    @DisplayName("isOverdue returns true when ACTIVE and past dueDate")
    void isOverdue_activeAndPastDue_returnsTrue() {
        loan.setDueDate(LocalDate.now().minusDays(1));
        assertTrue(loan.isOverdue());
    }

    @Test
    @DisplayName("isOverdue returns false when RETURNED even if past dueDate")
    void isOverdue_returnedAndPastDue_returnsFalse() {
        loan.setDueDate(LocalDate.now().minusDays(5));
        loan.setStatus(Loan.LoanStatus.RETURNED);
        assertFalse(loan.isOverdue());
    }

    @Test
    @DisplayName("LoanStatus enum labels are correct")
    void loanStatusEnum_hasCorrectLabels() {
        assertEquals("Dipinjam", Loan.LoanStatus.ACTIVE.getLabel());
        assertEquals("Dikembalikan", Loan.LoanStatus.RETURNED.getLabel());
        assertEquals("Terlambat", Loan.LoanStatus.OVERDUE.getLabel());
    }

    @Test
    @DisplayName("getDisplayName includes loan ID")
    void getDisplayName_includesLoanId() {
        loan.setId(7);
        assertTrue(loan.getDisplayName().contains("7"));
    }

    @Test
    @DisplayName("getDisplayName uses bookTitle when set")
    void getDisplayName_usesBookTitleWhenSet() {
        loan.setId(1);
        loan.setBookTitle("Clean Code");
        assertTrue(loan.getDisplayName().contains("Clean Code"));
    }

    @Test
    @DisplayName("setters update fields correctly")
    void setters_updateFieldsCorrectly() {
        LocalDate returnDate = LocalDate.now();
        loan.setReturnDate(returnDate);
        loan.setStatus(Loan.LoanStatus.RETURNED);
        loan.setMemberName("Budi");
        loan.setBookTitle("Design Patterns");

        assertEquals(returnDate, loan.getReturnDate());
        assertEquals(Loan.LoanStatus.RETURNED, loan.getStatus());
        assertEquals("Budi", loan.getMemberName());
        assertEquals("Design Patterns", loan.getBookTitle());
    }
}
