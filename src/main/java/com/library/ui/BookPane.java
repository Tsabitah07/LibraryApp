package com.library.ui;

import com.library.model.Book;
import com.library.observer.LibraryObserver;
import com.library.service.LibraryService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * JavaFX Pane untuk manajemen buku
 * Implements LibraryObserver (BEHAVIORAL PATTERN: Observer)
 */
public class BookPane extends BorderPane implements LibraryObserver {

    private final LibraryService service;
    private TableView<Book> tableView;
    private ObservableList<Book> bookList;
    private TextField searchField;

    // Form fields
    private TextField titleField, authorField, isbnField, yearField, categoryField;

    public BookPane(LibraryService service) {
        this.service = service;
        service.addObserver(this);
        buildUI();
        loadData();
    }

    private void buildUI() {
        setStyle("-fx-background-color: #f5f6fa;");
        setPadding(new Insets(16));

        // Top: search bar
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 12, 0));

        Label title = new Label("📚 Manajemen Buku");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1a1a2e"));

        searchField = new TextField();
        searchField.setPromptText("🔍 Cari judul/penulis...");
        searchField.setPrefWidth(200);
        styleTextField(searchField);
        searchField.textProperty().addListener((obs, old, val) -> {
            if (val.isBlank()) loadData();
            else {
                bookList.setAll(service.searchBooks(val));
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(title, spacer, searchField);
        setTop(topBar);

        // Center: table
        tableView = new TableView<>();
        tableView.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #1a1a2e;");
        bookList = FXCollections.observableArrayList();
        tableView.setItems(bookList);

        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(45);

        TableColumn<Book, String> titleCol = new TableColumn<>("Judul");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Book, String> authorCol = new TableColumn<>("Penulis");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(140);

        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        isbnCol.setPrefWidth(130);

        TableColumn<Book, Integer> yearCol = new TableColumn<>("Tahun");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));
        yearCol.setPrefWidth(60);

        TableColumn<Book, String> catCol = new TableColumn<>("Kategori");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setPrefWidth(110);

        TableColumn<Book, String> availCol = new TableColumn<>("Status");
        availCol.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        availCol.setPrefWidth(90);

        tableView.getColumns().addAll(idCol, titleCol, authorCol, isbnCol, yearCol, catCol, availCol);

        // Right: form panel
        VBox formPanel = buildFormPanel();
        formPanel.setPrefWidth(240);

        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(tableView, formPanel);
        splitPane.setDividerPositions(0.72);
        setCenter(splitPane);

        // Klik tabel isi form
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, book) -> {
            if (book != null) fillForm(book);
        });
    }

    private VBox buildFormPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(14));
        panel.setStyle("-fx-background-color: #ffffff;");

        Label formTitle = new Label("Form Buku");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        formTitle.setTextFill(Color.web("#1a1a2e"));

        titleField = new TextField(); titleField.setPromptText("Judul");
        authorField = new TextField(); authorField.setPromptText("Penulis");
        isbnField = new TextField(); isbnField.setPromptText("ISBN");
        yearField = new TextField(); yearField.setPromptText("Tahun");
        categoryField = new TextField(); categoryField.setPromptText("Kategori");

        for (TextField tf : new TextField[]{titleField, authorField, isbnField, yearField, categoryField}) {
            styleTextField(tf);
        }

        Button addBtn = new Button("➕ Tambah");
        Button updateBtn = new Button("✏️ Update");
        Button deleteBtn = new Button("🗑️ Hapus");
        Button clearBtn = new Button("🔄 Bersihkan");

        addBtn.setStyle("-fx-background-color: #0F828C; -fx-text-fill: #ffffff; -fx-background-radius: 5;");
        updateBtn.setStyle("-fx-background-color: #065084; -fx-text-fill: #ffffff; -fx-background-radius: 5;");
        deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: #ffffff; -fx-background-radius: 5;");
        clearBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: #ffffff; -fx-background-radius: 5;");

        addBtn.setOnAction(e -> handleAdd());
        updateBtn.setOnAction(e -> handleUpdate());
        deleteBtn.setOnAction(e -> handleDelete());
        clearBtn.setOnAction(e -> clearForm());

        HBox btnRow1 = new HBox(8, addBtn, updateBtn);
        HBox btnRow2 = new HBox(8, deleteBtn, clearBtn);

        panel.getChildren().addAll(formTitle, new Separator(),
            label("Judul:"), titleField,
            label("Penulis:"), authorField,
            label("ISBN:"), isbnField,
            label("Tahun:"), yearField,
            label("Kategori:"), categoryField,
            new Separator(), btnRow1, btnRow2);
        return panel;
    }

    private void handleAdd() {
        try {
            Book book = new Book(
                titleField.getText().trim(),
                authorField.getText().trim(),
                isbnField.getText().trim(),
                Integer.parseInt(yearField.getText().trim()),
                categoryField.getText().trim()
            );
            service.addBook(book);
            clearForm();
            loadData();
        } catch (Exception ex) {
            showAlert("Error", "Gagal menambah buku: " + ex.getMessage());
        }
    }

    private void handleUpdate() {
        Book selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Info", "Pilih buku terlebih dahulu!"); return; }
        try {
            selected.setTitle(titleField.getText().trim());
            selected.setAuthor(authorField.getText().trim());
            selected.setIsbn(isbnField.getText().trim());
            selected.setYear(Integer.parseInt(yearField.getText().trim()));
            selected.setCategory(categoryField.getText().trim());
            service.updateBook(selected);
            loadData();
        } catch (Exception ex) {
            showAlert("Error", "Gagal update buku: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        Book selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Info", "Pilih buku terlebih dahulu!"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus buku: " + selected.getTitle() + "?");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                service.deleteBook(selected.getId());
                clearForm();
                loadData();
            }
        });
    }

    private void fillForm(Book book) {
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn());
        yearField.setText(String.valueOf(book.getYear()));
        categoryField.setText(book.getCategory());
    }

    private void clearForm() {
        titleField.clear(); authorField.clear(); isbnField.clear();
        yearField.clear(); categoryField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void loadData() {
        bookList.setAll(service.getAllBooks());
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#555577"));
        l.setFont(Font.font("Arial", 11));
        return l;
    }

    private void styleTextField(TextField tf) {
        tf.setStyle("-fx-background-color: #f0f2f8; -fx-text-fill: #1a1a2e; -fx-prompt-text-fill: #8899aa; -fx-background-radius: 5;");
    }

    private void styleButton(Button btn, String color) {
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: #1a1a2e; -fx-background-radius: 5; -fx-font-size: 12;");
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @Override
    public void onDataChanged(String eventType, String message) {
        if (eventType.startsWith("BOOK")) {
            javafx.application.Platform.runLater(this::loadData);
        }
    }
}
