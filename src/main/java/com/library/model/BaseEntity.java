package com.library.model;

// Abstract class sebagai base - demonstrasi Inheritance & Polymorphism
public abstract class BaseEntity implements Persistable {

    // Attribute
    protected int id;
    protected String createdAt;

    // Constructor
    public BaseEntity() {
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public BaseEntity(int id) {
        this.id = id;
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    // Method - getter/setter (Encapsulation)
    @Override
    public int getId() { return id; }

    @Override
    public void setId(int id) { this.id = id; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    // Abstract method - wajib diimplementasi subclass (Polymorphism)
    public abstract String getDisplayName();

    // Method biasa yang bisa di-override
    @Override
    public String toString() {
        return "[" + getClass().getSimpleName() + " #" + id + "] " + getDisplayName();
    }
}
