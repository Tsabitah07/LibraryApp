package com.library.model;

// Class Book extends BaseEntity (Inheritance)
public class Book extends BaseEntity {

    // Attributes
    private String title;
    private String author;
    private String isbn;
    private int year;
    private String category;
    private boolean available;

    // Constructor default
    public Book() {
        super();
        this.available = true;
    }

    // Constructor dengan parameter
    public Book(String title, String author, String isbn, int year, String category) {
        super();
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
        this.category = category;
        this.available = true;
    }

    // Constructor lengkap (dari DB)
    public Book(int id, String title, String author, String isbn, int year, String category, boolean available) {
        super(id);
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
        this.category = category;
        this.available = available;
    }

    // Polymorphism - Override abstract method dari BaseEntity
    @Override
    public String getDisplayName() {
        return title + " by " + author;
    }

    // Method untuk cek ketersediaan
    public String getAvailabilityStatus() {
        return available ? "Tersedia" : "Dipinjam";
    }

    // Getters & Setters (Encapsulation)
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
