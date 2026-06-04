package com.library.ui;

import com.library.service.LibraryService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Main JavaFX Application
 * Entry point GUI dengan Tab-based navigation
 */
public class MainApp extends Application {

    private LibraryService libraryService;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        // Inisialisasi service (Facade + Singleton DB)
        libraryService = new LibraryService();

        // Register observer untuk status bar (BEHAVIORAL PATTERN: Observer)
        libraryService.addObserver((eventType, message) -> {
            if (statusLabel != null) {
                statusLabel.setText("✓ " + message);
                statusLabel.setTextFill(Color.web("#ffffff"));
            }
        });

        // Root layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #eef0f5;");

        // Header
        root.setTop(createHeader());

        // Tab pane - main content
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: #f5f6fa; -fx-tab-min-width: 120;");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab dashboardTab = new Tab("📊 Dashboard", new DashboardPane(libraryService));
        Tab bookTab = new Tab("📚 Buku", new BookPane(libraryService));
        Tab memberTab = new Tab("👥 Anggota", new MemberPane(libraryService));
        Tab loanTab = new Tab("📋 Peminjaman", new LoanPane(libraryService));

        tabPane.getTabs().addAll(dashboardTab, bookTab, memberTab, loanTab);
        root.setCenter(tabPane);

        // Status bar bawah
        statusLabel = new Label("Selamat datang di Sistem Perpustakaan Digital");
        statusLabel.setPadding(new Insets(6, 16, 6, 16));
        statusLabel.setFont(Font.font("Monospace", 12));
        statusLabel.setTextFill(Color.web("#ffffff"));
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setStyle("-fx-background-color: #065084;");
        root.setBottom(statusLabel);

        Scene scene = new Scene(root, 900, 620);
        primaryStage.setTitle("📖 Library Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
        primaryStage.setOnCloseRequest(e -> com.library.util.DatabaseManager.getInstance().close());
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 20, 14, 20));
        header.setStyle("-fx-background-color: #065084;");

        Label title = new Label("📖 Library Management System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#ffffff"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label subtitle = new Label("Sistem Perpustakaan Digital v1.0");
        subtitle.setFont(Font.font("Arial", 12));
        subtitle.setTextFill(Color.web("#F5F5F5").deriveColor(0, 1, 1, 0.65));

        header.getChildren().addAll(title, spacer, subtitle);
        return header;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
