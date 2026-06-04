package com.library.ui;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.observer.LibraryObserver;
import com.library.service.LibraryService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Dashboard pane - menampilkan statistik perpustakaan
 * Implements LibraryObserver untuk auto-update (BEHAVIORAL PATTERN: Observer)
 */
public class DashboardPane extends VBox implements LibraryObserver {

    private final LibraryService service;
    private Label bookCountLabel, memberCountLabel, loanCountLabel;
    private VBox recentLoansBox;

    public DashboardPane(LibraryService service) {
        this.service = service;
        service.addObserver(this);
        buildUI();
        refresh();
    }

    private void buildUI() {
        setSpacing(20);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #f5f6fa;");

        Label title = new Label("Dashboard Perpustakaan");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#1a1a2e"));

        // Stat cards row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        bookCountLabel = new Label("0");
        memberCountLabel = new Label("0");
        loanCountLabel = new Label("0");

        statsRow.getChildren().addAll(
            createStatCard("📚 Total Buku", bookCountLabel, "#320A6B"),
            createStatCard("👥 Total Anggota", memberCountLabel, "#065084"),
            createStatCard("📋 Peminjaman Aktif", loanCountLabel, "#0F828C")
        );

        // Recent loans
        Label recentTitle = new Label("📋 Peminjaman Terbaru");
        recentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        recentTitle.setTextFill(Color.web("#1a5fa0"));

        recentLoansBox = new VBox(8);

        getChildren().addAll(title, statsRow, recentTitle, recentLoansBox);
    }

    private VBox createStatCard(String labelText, Label valueLabel, String color) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20, 30, 20, 30));
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12;");
        card.setMinWidth(160);

        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("Arial", 13));
        lbl.setTextFill(Color.web("#ffffff"));

        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        valueLabel.setTextFill(Color.web("#ffffff"));

        card.getChildren().addAll(lbl, valueLabel);
        return card;
    }

    private void refresh() {
        bookCountLabel.setText(String.valueOf(service.countBooks()));
        memberCountLabel.setText(String.valueOf(service.countMembers()));
        loanCountLabel.setText(String.valueOf(service.countActiveLoans()));

        recentLoansBox.getChildren().clear();
        List<Loan> loans = service.getAllLoans();
        int count = Math.min(5, loans.size());
        for (int i = 0; i < count; i++) {
            Loan loan = loans.get(i);
            HBox row = new HBox(12);
            row.setPadding(new Insets(8, 12, 8, 12));
            row.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 8;");
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label loanInfo = new Label("📗 " + loan.getBookTitle() + "  |  👤 " + loan.getMemberName());
            loanInfo.setTextFill(Color.web("#333355"));
            loanInfo.setFont(Font.font("Arial", 13));

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            String statusColor = loan.getStatus() == Loan.LoanStatus.ACTIVE ? "#2ecc71" : "#a0a0b0";
            Label status = new Label(loan.getStatus().getLabel());
            status.setTextFill(Color.web(statusColor));
            status.setFont(Font.font("Arial", FontWeight.BOLD, 12));

            row.getChildren().addAll(loanInfo, spacer, status);
            recentLoansBox.getChildren().add(row);
        }

        if (loans.isEmpty()) {
            Label empty = new Label("Belum ada data peminjaman.");
            empty.setTextFill(Color.web("#999aaa"));
            recentLoansBox.getChildren().add(empty);
        }
    }

    @Override
    public void onDataChanged(String eventType, String message) {
        javafx.application.Platform.runLater(this::refresh);
    }
}
