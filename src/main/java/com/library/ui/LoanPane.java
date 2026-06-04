package com.library.ui;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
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
 * Pane untuk manajemen peminjaman dan pengembalian buku
 */
public class LoanPane extends BorderPane implements LibraryObserver {

    private final LibraryService service;
    private TableView<Loan> tableView;
    private ObservableList<Loan> loanList;

    private ComboBox<Book> bookCombo;
    private ComboBox<Member> memberCombo;

    public LoanPane(LibraryService service) {
        this.service = service;
        service.addObserver(this);
        buildUI();
        loadData();
    }

    private void buildUI() {
        setStyle("-fx-background-color: #f5f6fa;");
        setPadding(new Insets(16));

        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 12, 0));
        Label title = new Label("📋 Peminjaman & Pengembalian");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1a1a2e"));
        topBar.getChildren().add(title);
        setTop(topBar);

        // Table
        tableView = new TableView<>();
        tableView.setStyle("-fx-background-color: #ffffff;");
        loanList = FXCollections.observableArrayList();
        tableView.setItems(loanList);

        TableColumn<Loan, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(45);

        TableColumn<Loan, String> bookCol = new TableColumn<>("Judul Buku");
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        bookCol.setPrefWidth(200);

        TableColumn<Loan, String> memberCol = new TableColumn<>("Anggota");
        memberCol.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        memberCol.setPrefWidth(140);

        TableColumn<Loan, String> loanDateCol = new TableColumn<>("Tgl Pinjam");
        loanDateCol.setCellValueFactory(new PropertyValueFactory<>("loanDate"));
        loanDateCol.setPrefWidth(100);

        TableColumn<Loan, String> dueDateCol = new TableColumn<>("Batas Kembali");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setPrefWidth(110);

        TableColumn<Loan, String> returnDateCol = new TableColumn<>("Tgl Kembali");
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        returnDateCol.setPrefWidth(100);

        TableColumn<Loan, Loan.LoanStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(90);

        tableView.getColumns().addAll(idCol, bookCol, memberCol, loanDateCol, dueDateCol, returnDateCol, statusCol);

        VBox formPanel = buildFormPanel();
        formPanel.setPrefWidth(250);

        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(tableView, formPanel);
        splitPane.setDividerPositions(0.72);
        setCenter(splitPane);
    }

    private VBox buildFormPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14));
        panel.setStyle("-fx-background-color: #ffffff;");

        // BORROW SECTION
        Label borrowTitle = new Label("📥 Pinjam Buku");
        borrowTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        borrowTitle.setTextFill(Color.web("#1a5fa0"));

        List<Book> availableBooks = service.getAllBooks().stream()
            .filter(Book::isAvailable).toList();
        bookCombo = new ComboBox<>(FXCollections.observableArrayList(availableBooks));
        bookCombo.setPromptText("Pilih Buku...");
        bookCombo.setMaxWidth(Double.MAX_VALUE);
        bookCombo.setStyle("-fx-background-color: #f0f2f8; -fx-text-fill: #1a1a2e;");
        bookCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Book b, boolean empty) {
                super.updateItem(b, empty);
                setText(empty || b == null ? null : b.getTitle());
            }
        });
        bookCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Book b, boolean empty) {
                super.updateItem(b, empty);
                setText(empty || b == null ? "Pilih Buku..." : b.getTitle());
                setTextFill(Color.web("#1a1a2e"));
            }
        });

        memberCombo = new ComboBox<>(FXCollections.observableArrayList(service.getAllMembers()));
        memberCombo.setPromptText("Pilih Anggota...");
        memberCombo.setMaxWidth(Double.MAX_VALUE);
        memberCombo.setStyle("-fx-background-color: #f0f2f8; -fx-text-fill: #1a1a2e;");
        memberCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Member m, boolean empty) {
                super.updateItem(m, empty);
                setText(empty || m == null ? null : m.getName());
            }
        });
        memberCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Member m, boolean empty) {
                super.updateItem(m, empty);
                setText(empty || m == null ? "Pilih Anggota..." : m.getName());
                setTextFill(Color.web("#1a1a2e"));
            }
        });

        Button borrowBtn = new Button("📥 Pinjam Sekarang");
        borrowBtn.setStyle("-fx-background-color: #0F828C; -fx-text-fill: #ffffff; -fx-font-size: 13; -fx-background-radius: 6;");
        borrowBtn.setMaxWidth(Double.MAX_VALUE);
        borrowBtn.setOnAction(e -> {
            if (bookCombo.getValue() == null || memberCombo.getValue() == null) {
                showAlert("Perhatian", "Pilih buku dan anggota terlebih dahulu!");
                return;
            }
            String result = service.borrowBook(bookCombo.getValue().getId(), memberCombo.getValue().getId());
            showAlert("Info", result);
            refreshCombos();
            loadData();
        });

        Separator sep = new Separator();
        sep.setPadding(new Insets(6, 0, 6, 0));

        // RETURN SECTION
        Label returnTitle = new Label("📤 Kembalikan Buku");
        returnTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        returnTitle.setTextFill(Color.web("#c05a00"));

        Label returnHint = new Label("Klik baris pada tabel, lalu klik tombol di bawah");
        returnHint.setTextFill(Color.web("#777788"));
        returnHint.setFont(Font.font("Arial", 11));
        returnHint.setWrapText(true);

        Button returnBtn = new Button("📤 Kembalikan Buku Terpilih");
        returnBtn.setStyle("-fx-background-color: #065084; -fx-text-fill: #ffffff; -fx-font-size: 13; -fx-background-radius: 6;");
        returnBtn.setMaxWidth(Double.MAX_VALUE);
        returnBtn.setOnAction(e -> {
            Loan selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) { showAlert("Info", "Pilih baris peminjaman di tabel!"); return; }
            String result = service.returnBook(selected.getId());
            showAlert("Info", result);
            refreshCombos();
            loadData();
        });

        panel.getChildren().addAll(
            borrowTitle,
            lbl("Buku Tersedia:"), bookCombo,
            lbl("Anggota:"), memberCombo,
            borrowBtn,
            sep,
            returnTitle, returnHint,
            returnBtn
        );
        return panel;
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#555577"));
        l.setFont(Font.font("Arial", 11));
        return l;
    }

    private void refreshCombos() {
        List<Book> available = service.getAllBooks().stream().filter(Book::isAvailable).toList();
        bookCombo.setItems(FXCollections.observableArrayList(available));
        memberCombo.setItems(FXCollections.observableArrayList(service.getAllMembers()));
    }

    private void loadData() { loanList.setAll(service.getAllLoans()); }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @Override
    public void onDataChanged(String eventType, String message) {
        javafx.application.Platform.runLater(() -> { loadData(); refreshCombos(); });
    }
}
