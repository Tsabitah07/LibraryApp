package com.library.ui;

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

public class MemberPane extends BorderPane implements LibraryObserver {

    private final LibraryService service;
    private TableView<Member> tableView;
    private ObservableList<Member> memberList;
    private TextField nameField, emailField, phoneField;
    private ComboBox<Member.MemberType> typeCombo;

    public MemberPane(LibraryService service) {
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
        Label title = new Label("👥 Manajemen Anggota");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1a1a2e"));
        topBar.getChildren().add(title);
        setTop(topBar);

        tableView = new TableView<>();
        tableView.setStyle("-fx-background-color: #ffffff;");
        memberList = FXCollections.observableArrayList();
        tableView.setItems(memberList);

        TableColumn<Member, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(45);

        TableColumn<Member, String> nameCol = new TableColumn<>("Nama");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(170);

        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(170);

        TableColumn<Member, String> phoneCol = new TableColumn<>("Telepon");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(120);

        TableColumn<Member, Member.MemberType> typeCol = new TableColumn<>("Tipe");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("memberType"));
        typeCol.setPrefWidth(90);

        tableView.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, typeCol);

        VBox formPanel = buildFormPanel();
        formPanel.setPrefWidth(240);

        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(tableView, formPanel);
        splitPane.setDividerPositions(0.72);
        setCenter(splitPane);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, m) -> {
            if (m != null) fillForm(m);
        });
    }

    private VBox buildFormPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(14));
        panel.setStyle("-fx-background-color: #ffffff;");

        Label formTitle = new Label("Form Anggota");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        formTitle.setTextFill(Color.web("#1a1a2e"));

        nameField = new TextField(); nameField.setPromptText("Nama Lengkap");
        emailField = new TextField(); emailField.setPromptText("Email");
        phoneField = new TextField(); phoneField.setPromptText("No. Telepon");
        typeCombo = new ComboBox<>(FXCollections.observableArrayList(Member.MemberType.values()));
        typeCombo.setValue(Member.MemberType.STUDENT);
        typeCombo.setStyle("-fx-background-color: #f0f2f8; -fx-text-fill: #1a1a2e;");
        typeCombo.setMaxWidth(Double.MAX_VALUE);

        for (TextField tf : new TextField[]{nameField, emailField, phoneField}) {
            tf.setStyle("-fx-background-color: #f0f2f8; -fx-text-fill: #1a1a2e; -fx-prompt-text-fill: #8899aa; -fx-background-radius: 5;");
        }

        Button addBtn = new Button("➕ Tambah");
        Button updateBtn = new Button("✏️ Update");
        Button deleteBtn = new Button("🗑️ Hapus");

        addBtn.setStyle("-fx-background-color: #0F828C; -fx-text-fill: #ffffff; -fx-background-radius: 5;");
        updateBtn.setStyle("-fx-background-color: #065084; -fx-text-fill: #ffffff; -fx-background-radius: 5;");
        deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: #ffffff; -fx-background-radius: 5;");

        addBtn.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(addBtn, Priority.ALWAYS);
        updateBtn.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(updateBtn, Priority.ALWAYS);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);

        addBtn.setOnAction(e -> {
            try {
                Member m = new Member(nameField.getText().trim(), emailField.getText().trim(),
                    phoneField.getText().trim(), typeCombo.getValue());
                service.addMember(m);
                clearForm(); loadData();
            } catch (Exception ex) { showAlert("Error", ex.getMessage()); }
        });

        updateBtn.setOnAction(e -> {
            Member sel = tableView.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Info", "Pilih anggota terlebih dahulu!"); return; }
            sel.setName(nameField.getText().trim());
            sel.setEmail(emailField.getText().trim());
            sel.setPhone(phoneField.getText().trim());
            sel.setMemberType(typeCombo.getValue());
            service.updateMember(sel);
            clearForm(); loadData();
        });

        deleteBtn.setOnAction(e -> {
            Member sel = tableView.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Info", "Pilih anggota terlebih dahulu!"); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus anggota: " + sel.getName() + "?");
            confirm.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) { service.deleteMember(sel.getId()); clearForm(); loadData(); }
            });
        });

        panel.getChildren().addAll(
            formTitle, new Separator(),
            lbl("Nama:"), nameField,
            lbl("Email:"), emailField,
            lbl("Telepon:"), phoneField,
            lbl("Tipe Anggota:"), typeCombo,
            new Separator(),
            new HBox(8, addBtn, updateBtn), deleteBtn
        );
        return panel;
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#555577"));
        l.setFont(Font.font("Arial", 11));
        return l;
    }

    private void fillForm(Member m) {
        nameField.setText(m.getName());
        emailField.setText(m.getEmail());
        phoneField.setText(m.getPhone());
        typeCombo.setValue(m.getMemberType());
    }

    private void clearForm() {
        nameField.clear(); emailField.clear(); phoneField.clear();
        typeCombo.setValue(Member.MemberType.STUDENT);
        tableView.getSelectionModel().clearSelection();
    }

    private void loadData() { memberList.setAll(service.getAllMembers()); }

    private void showAlert(String title, String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }

    @Override
    public void onDataChanged(String eventType, String message) {
        if (eventType.startsWith("MEMBER")) javafx.application.Platform.runLater(this::loadData);
    }
}
