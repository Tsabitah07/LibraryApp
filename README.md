# Library Management System - Tugas Akhir OOP Java

## 📋 Deskripsi Program

Program **Sistem Manajemen Perpustakaan Digital** menggunakan JavaFX dengan SQLite. Fitur:
- Manajemen buku (CRUD)
- Manajemen anggota perpustakaan
- Peminjaman dan pengembalian buku
- Dashboard statistik real-time

---

## ✅ Pemenuhan Poin Penilaian

| No | Kriteria | Implementasi | Poin |
|----|----------|-------------|------|
| 3a | **Class** | Book, Member, Loan, LibraryService, dll | 3% |
| 3b | **Object** | Instansiasi semua class di DAO & Service | 2% |
| 3c | **Interface** | `Persistable`, `GenericDAO<T>`, `LibraryObserver`, `Observable` | 3% |
| 3d | **Inheritance** | `Book`, `Member`, `Loan` → extends `BaseEntity` | 3% |
| 3e | **Polymorphism** | `getDisplayName()` di-override tiap subclass | 3% |
| 3f | **Attribute** | Semua class punya atribut private dengan getter/setter | 2% |
| 3g | **Method** | Method di semua class + business logic di Service | 2% |
| 4 | **JavaFX** | `MainApp`, `BookPane`, `MemberPane`, `LoanPane`, `DashboardPane` | 8% |
| 5 | **Maven** | `pom.xml` dengan dependency JavaFX + SQLite JDBC | 5% |
| 6 | **SQLite** | `DatabaseManager` dengan tabel books, members, loans | 6% |
| 7 | **ORM** | `BookDAO`, `MemberDAO`, `LoanDAO` — mapRow() method | 5% |
| 8 | **SOLID** | SRP, OCP, DIP diterapkan di DAO dan Service | 4% |
| 9 | **Creational Pattern** | **Singleton** — `DatabaseManager.getInstance()` | 3% |
| 10 | **Structural Pattern** | **Facade** — `LibraryService` menyederhanakan DAO | 3% |
| 11 | **Behavioral Pattern** | **Observer** — `LibraryObserver` + `Observable` | 3% |

---

## 🏗️ Arsitektur Program

```
com.library
├── model/
│   ├── Persistable.java         ← Interface (SOLID: ISP)
│   ├── BaseEntity.java          ← Abstract class (Inheritance)
│   ├── Book.java                ← extends BaseEntity
│   ├── Member.java              ← extends BaseEntity
│   └── Loan.java                ← extends BaseEntity
├── dao/
│   ├── GenericDAO.java          ← Generic Interface (SOLID: DIP)
│   ├── BookDAO.java             ← ORM untuk Book
│   ├── MemberDAO.java           ← ORM untuk Member
│   └── LoanDAO.java             ← ORM untuk Loan
├── observer/
│   ├── LibraryObserver.java     ← Observer Interface (Behavioral Pattern)
│   └── Observable.java          ← Observable Interface
├── service/
│   └── LibraryService.java      ← Facade (Structural) + Observable
├── util/
│   └── DatabaseManager.java     ← Singleton (Creational Pattern) + SQLite
└── ui/
    ├── MainApp.java             ← JavaFX Application entry point
    ├── DashboardPane.java       ← Tab Dashboard
    ├── BookPane.java            ← Tab Manajemen Buku
    ├── MemberPane.java          ← Tab Manajemen Anggota
    └── LoanPane.java            ← Tab Peminjaman
```

---

## 🚀 Cara Menjalankan

### Prasyarat
- Java 17 atau lebih baru
- Maven 3.6+

### Langkah
```bash
# 1. Clone/extract project
cd LibraryApp

# 2. Build dengan Maven
mvn clean install

# 3. Jalankan dengan JavaFX Maven Plugin
mvn javafx:run
```

---

## 🎨 Design Patterns yang Digunakan

### 1. Creational: Singleton (DatabaseManager)
```java
// Hanya satu instance koneksi database di seluruh aplikasi
DatabaseManager db = DatabaseManager.getInstance();
Connection conn = db.getConnection();
```

### 2. Structural: Facade (LibraryService)
```java
// UI tidak perlu tahu detail DAO - cukup panggil service
LibraryService service = new LibraryService();
service.borrowBook(bookId, memberId);  // Facade menyederhanakan proses kompleks
```

### 3. Behavioral: Observer (LibraryObserver)
```java
// Dashboard otomatis refresh saat ada perubahan data
service.addObserver((eventType, message) -> {
    refreshDashboard();  // Dipanggil otomatis saat ada event
});
```

---

## 💡 SOLID Principles

| Prinsip | Implementasi |
|---------|-------------|
| **S** - Single Responsibility | Setiap DAO hanya menangani satu entity |
| **O** - Open/Closed | `GenericDAO<T>` dapat di-extend tanpa mengubah interface |
| **I** - Interface Segregation | `Persistable` terpisah dari `LibraryObserver` |
| **D** - Dependency Inversion | `LibraryService` bergantung pada interface `GenericDAO`, bukan implementasi |
