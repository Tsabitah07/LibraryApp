package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.LoanDAO;
import com.library.dao.MemberDAO;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.observer.LibraryObserver;
import com.library.observer.Observable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * STRUCTURAL PATTERN: Facade
 * LibraryService menyederhanakan antarmuka kompleks dari DAO-DAO yang ada.
 * Client (UI) hanya perlu bicara dengan LibraryService.
 *
 * Juga implements Observable (BEHAVIORAL PATTERN: Observer)
 * SOLID: Open/Closed - terbuka untuk extension (tambah fitur) tertutup untuk modification
 */
public class LibraryService implements Observable {

    // DAO instances (dependency injection manual)
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    // Observer list
    private final List<LibraryObserver> observers = new ArrayList<>();

    public LibraryService() {
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
        this.loanDAO = new LoanDAO();
    }

    // ==================== OBSERVER PATTERN ====================

    @Override
    public void addObserver(LibraryObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(LibraryObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String eventType, String message) {
        for (LibraryObserver obs : observers) {
            obs.onDataChanged(eventType, message);
        }
    }

    // ==================== BOOK OPERATIONS (Facade) ====================

    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    public List<Book> searchBooks(String keyword) {
        return bookDAO.search(keyword);
    }

    public void addBook(Book book) {
        bookDAO.save(book);
        notifyObservers("BOOK_ADDED", "Buku ditambahkan: " + book.getTitle());
    }

    public void updateBook(Book book) {
        bookDAO.update(book);
        notifyObservers("BOOK_UPDATED", "Buku diperbarui: " + book.getTitle());
    }

    public void deleteBook(int id) {
        Optional<Book> book = bookDAO.findById(id);
        bookDAO.delete(id);
        notifyObservers("BOOK_DELETED", "Buku dihapus: " + book.map(Book::getTitle).orElse("#" + id));
    }

    // ==================== MEMBER OPERATIONS (Facade) ====================

    public List<Member> getAllMembers() {
        return memberDAO.findAll();
    }

    public void addMember(Member member) {
        memberDAO.save(member);
        notifyObservers("MEMBER_ADDED", "Anggota ditambahkan: " + member.getName());
    }

    public void updateMember(Member member) {
        memberDAO.update(member);
        notifyObservers("MEMBER_UPDATED", "Anggota diperbarui: " + member.getName());
    }

    public void deleteMember(int id) {
        memberDAO.delete(id);
        notifyObservers("MEMBER_DELETED", "Anggota dihapus #" + id);
    }

    // ==================== LOAN OPERATIONS (Facade + Business Logic) ====================

    public List<Loan> getAllLoans() {
        return loanDAO.findAll();
    }

    public String borrowBook(int bookId, int memberId) {
        // Business rule: cek apakah buku tersedia
        Optional<Book> bookOpt = bookDAO.findById(bookId);
        if (bookOpt.isEmpty()) return "Buku tidak ditemukan.";
        Book book = bookOpt.get();
        if (!book.isAvailable()) return "Buku sedang dipinjam.";

        // Buat loan baru
        Loan loan = new Loan(bookId, memberId);
        loanDAO.save(loan);

        // Update status buku
        book.setAvailable(false);
        bookDAO.update(book);

        notifyObservers("BOOK_BORROWED",
            "Buku '" + book.getTitle() + "' dipinjam. Batas: " + loan.getDueDate());
        return "Berhasil! Batas pengembalian: " + loan.getDueDate();
    }

    public String returnBook(int loanId) {
        Optional<Loan> loanOpt = loanDAO.findById(loanId);
        if (loanOpt.isEmpty()) return "Data peminjaman tidak ditemukan.";

        Loan loan = loanOpt.get();
        if (loan.getStatus() == Loan.LoanStatus.RETURNED) return "Buku sudah dikembalikan sebelumnya.";

        // Update loan
        loan.setReturnDate(LocalDate.now());
        loan.setStatus(Loan.LoanStatus.RETURNED);
        loanDAO.update(loan);

        // Update buku jadi tersedia
        Optional<Book> bookOpt = bookDAO.findById(loan.getBookId());
        bookOpt.ifPresent(book -> {
            book.setAvailable(true);
            bookDAO.update(book);
        });

        notifyObservers("BOOK_RETURNED",
            "Buku dikembalikan: " + bookOpt.map(Book::getTitle).orElse(""));
        return "Buku berhasil dikembalikan!";
    }

    // Stats untuk dashboard
    public int countBooks() { return getAllBooks().size(); }
    public int countMembers() { return getAllMembers().size(); }
    public int countActiveLoans() {
        return (int) getAllLoans().stream()
            .filter(l -> l.getStatus() == Loan.LoanStatus.ACTIVE)
            .count();
    }
}
