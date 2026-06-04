package com.library.dao;

import com.library.model.Loan;
import com.library.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Object Relational Mapping untuk Loan (Peminjaman)
 * Termasuk JOIN query untuk mendapatkan info buku dan anggota
 */
public class LoanDAO implements GenericDAO<Loan> {

    private final Connection conn;

    public LoanDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan loan = new Loan(
            rs.getInt("id"),
            rs.getInt("book_id"),
            rs.getInt("member_id"),
            LocalDate.parse(rs.getString("loan_date")),
            LocalDate.parse(rs.getString("due_date")),
            rs.getString("return_date") != null ? LocalDate.parse(rs.getString("return_date")) : null,
            Loan.LoanStatus.valueOf(rs.getString("status"))
        );
        // Coba ambil join data kalau ada
        try { loan.setBookTitle(rs.getString("book_title")); } catch (SQLException ignored) {}
        try { loan.setMemberName(rs.getString("member_name")); } catch (SQLException ignored) {}
        return loan;
    }

    @Override
    public void save(Loan loan) {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date, due_date, status, created_at) VALUES (?,?,?,?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getMemberId());
            ps.setString(3, loan.getLoanDate().toString());
            ps.setString(4, loan.getDueDate().toString());
            ps.setString(5, loan.getStatus().name());
            ps.setString(6, loan.getCreatedAt());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal simpan peminjaman: " + e.getMessage());
        }
    }

    @Override
    public void update(Loan loan) {
        String sql = "UPDATE loans SET return_date=?, status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loan.getReturnDate() != null ? loan.getReturnDate().toString() : null);
            ps.setString(2, loan.getStatus().name());
            ps.setInt(3, loan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal update peminjaman: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM loans WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal hapus peminjaman: " + e.getMessage());
        }
    }

    @Override
    public Optional<Loan> findById(int id) {
        String sql = """
            SELECT l.*, b.title as book_title, m.name as member_name
            FROM loans l
            JOIN books b ON l.book_id = b.id
            JOIN members m ON l.member_id = m.id
            WHERE l.id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Loan> findAll() {
        List<Loan> loans = new ArrayList<>();
        String sql = """
            SELECT l.*, b.title as book_title, m.name as member_name
            FROM loans l
            JOIN books b ON l.book_id = b.id
            JOIN members m ON l.member_id = m.id
            ORDER BY l.id DESC
        """;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) loans.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loans;
    }

    // Cari active loans by member
    public List<Loan> findActiveByMember(int memberId) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT l.*, b.title as book_title, m.name as member_name FROM loans l JOIN books b ON l.book_id = b.id JOIN members m ON l.member_id = m.id WHERE l.member_id=? AND l.status='ACTIVE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) loans.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loans;
    }
}
