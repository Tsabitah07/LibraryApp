package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * CREATIONAL PATTERN: Singleton
 * Memastikan hanya ada satu koneksi database di seluruh aplikasi.
 * Ini juga contoh implementasi SOLID - Single Responsibility Principle
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:library.db";
    private static DatabaseManager instance; // Singleton instance
    private Connection connection;

    // Private constructor - mencegah instantiasi langsung
    private DatabaseManager() {
        try {
            this.connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
            System.out.println("[DB] Koneksi SQLite berhasil.");
        } catch (SQLException e) {
            throw new RuntimeException("Gagal koneksi database: " + e.getMessage());
        }
    }

    // Static method untuk mendapatkan instance (Singleton)
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mendapatkan koneksi: " + e.getMessage());
        }
        return connection;
    }

    // Inisialisasi tabel
    private void initializeDatabase() throws SQLException {
        Statement stmt = connection.createStatement();

        // Tabel books
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS books (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                author TEXT NOT NULL,
                isbn TEXT UNIQUE,
                year INTEGER,
                category TEXT,
                available INTEGER DEFAULT 1,
                created_at TEXT
            )
        """);

        // Tabel members
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS members (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE,
                phone TEXT,
                member_type TEXT DEFAULT 'STUDENT',
                created_at TEXT
            )
        """);

        // Tabel loans
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS loans (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                member_id INTEGER NOT NULL,
                loan_date TEXT NOT NULL,
                due_date TEXT NOT NULL,
                return_date TEXT,
                status TEXT DEFAULT 'ACTIVE',
                created_at TEXT,
                FOREIGN KEY (book_id) REFERENCES books(id),
                FOREIGN KEY (member_id) REFERENCES members(id)
            )
        """);

        stmt.close();
        seedSampleData();
    }

    // Isi data contoh jika tabel kosong
    private void seedSampleData() throws SQLException {
        Statement check = connection.createStatement();
        var rs = check.executeQuery("SELECT COUNT(*) FROM books");
        if (rs.getInt(1) > 0) {
            rs.close(); check.close();
            return;
        }
        rs.close(); check.close();

        Statement seed = connection.createStatement();
        seed.execute("INSERT INTO books (title, author, isbn, year, category) VALUES ('Clean Code', 'Robert C. Martin', '978-0132350884', 2008, 'Programming')");
        seed.execute("INSERT INTO books (title, author, isbn, year, category) VALUES ('Design Patterns', 'Gang of Four', '978-0201633610', 1994, 'Programming')");
        seed.execute("INSERT INTO books (title, author, isbn, year, category) VALUES ('The Pragmatic Programmer', 'David Thomas', '978-0135957059', 2019, 'Programming')");
        seed.execute("INSERT INTO books (title, author, isbn, year, category) VALUES ('Introduction to Algorithms', 'Cormen et al.', '978-0262033848', 2009, 'Computer Science')");
        seed.execute("INSERT INTO members (name, email, phone, member_type) VALUES ('Budi Santoso', 'budi@example.com', '081234567890', 'STUDENT')");
        seed.execute("INSERT INTO members (name, email, phone, member_type) VALUES ('Ani Wijaya', 'ani@example.com', '082345678901', 'TEACHER')");
        seed.close();
        System.out.println("[DB] Sample data berhasil ditambahkan.");
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
