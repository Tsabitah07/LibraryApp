package com.library.dao;

import com.library.model.Book;
import com.library.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Object Relational Mapping (ORM) untuk Book
 * Memetakan objek Java <-> tabel 'books' di SQLite
 * SOLID: Single Responsibility - hanya bertanggung jawab untuk akses data Book
 */
public class BookDAO implements GenericDAO<Book> {

    private final Connection conn;

    public BookDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // Mapping ResultSet -> Book Object (ORM)
    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("isbn"),
            rs.getInt("year"),
            rs.getString("category"),
            rs.getInt("available") == 1
        );
    }

    @Override
    public void save(Book book) {
        String sql = "INSERT INTO books (title, author, isbn, year, category, available, created_at) VALUES (?,?,?,?,?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setInt(4, book.getYear());
            ps.setString(5, book.getCategory());
            ps.setInt(6, book.isAvailable() ? 1 : 0);
            ps.setString(7, book.getCreatedAt());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan buku: " + e.getMessage());
        }
    }

    @Override
    public void update(Book book) {
        String sql = "UPDATE books SET title=?, author=?, isbn=?, year=?, category=?, available=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setInt(4, book.getYear());
            ps.setString(5, book.getCategory());
            ps.setInt(6, book.isAvailable() ? 1 : 0);
            ps.setInt(7, book.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal update buku: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal hapus buku: " + e.getMessage());
        }
    }

    @Override
    public Optional<Book> findById(int id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM books WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM books ORDER BY title")) {
            while (rs.next()) books.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }

    // Method tambahan: search by title atau author
    public List<Book> search(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) books.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }
}
