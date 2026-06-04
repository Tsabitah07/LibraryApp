package com.library.model;

import java.time.LocalDate;

// Class Loan - peminjaman buku (Inheritance)
public class Loan extends BaseEntity {

    private int bookId;
    private int memberId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public enum LoanStatus {
        ACTIVE("Dipinjam"),
        RETURNED("Dikembalikan"),
        OVERDUE("Terlambat");

        private final String label;
        LoanStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    // For display purposes (joined data)
    private String bookTitle;
    private String memberName;

    public Loan() {
        super();
        this.loanDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(7);
        this.status = LoanStatus.ACTIVE;
    }

    public Loan(int bookId, int memberId) {
        super();
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(7);
        this.status = LoanStatus.ACTIVE;
    }

    public Loan(int id, int bookId, int memberId, LocalDate loanDate, LocalDate dueDate,
                LocalDate returnDate, LoanStatus status) {
        super(id);
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    // Polymorphism
    @Override
    public String getDisplayName() {
        return "Loan #" + id + " | " + (bookTitle != null ? bookTitle : "Book #" + bookId);
    }

    // Method bisnis: cek apakah terlambat
    public boolean isOverdue() {
        return status == LoanStatus.ACTIVE && LocalDate.now().isAfter(dueDate);
    }

    // Getters & Setters
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
}
