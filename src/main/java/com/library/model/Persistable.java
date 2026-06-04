package com.library.model;

// Interface Segregation Principle (SOLID)
// Setiap entitas yang bisa disimpan ke DB harus implements ini
public interface Persistable {
    int getId();
    void setId(int id);
}
