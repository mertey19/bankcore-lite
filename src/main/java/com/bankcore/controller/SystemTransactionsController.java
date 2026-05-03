package com.bankcore.controller;

import com.bankcore.dto.TransactionFilter;
import com.bankcore.model.TransactionType;
import com.bankcore.util.UiAlerts;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class SystemTransactionsController extends BaseController implements Refreshable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private TextField accountFilterField;
    @FXML
    private DatePicker fromPicker;
    @FXML
    private DatePicker toPicker;
    @FXML
    private ComboBox<TransactionType> typeCombo;
    @FXML
    private TableView<com.bankcore.model.Transaction> table;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, Long> colId;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, String> colWhen;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, ?> colType;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, Long> colSrc;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, Long> colTgt;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, String> colAmt;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, String> colDesc;
    @FXML
    private TableColumn<com.bankcore.model.Transaction, ?> colStat;

    @FXML
    private void initialize() {
        typeCombo.setItems(FXCollections.observableArrayList(TransactionType.values()));
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colWhen.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getOccurredAt().format(FMT)));
        colType.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
        colSrc.setCellValueFactory(new PropertyValueFactory<>("sourceAccountId"));
        colTgt.setCellValueFactory(new PropertyValueFactory<>("targetAccountId"));
        colAmt.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getAmount().toPlainString()));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colStat.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    @Override
    public void onShow() {
        clearFilters();
    }

    @FXML
    private void applyFilter() {
        Long accId = null;
        String raw = accountFilterField.getText().trim();
        if (!raw.isEmpty()) {
            try {
                accId = Long.parseLong(raw);
            } catch (NumberFormatException e) {
                UiAlerts.error("Filter", "Account id must be numeric.");
                return;
            }
        }
        var f = new TransactionFilter(accId, fromPicker.getValue(), toPicker.getValue(),
                typeCombo.getSelectionModel().getSelectedItem());
        try {
            table.setItems(FXCollections.observableArrayList(app.getTransactionService().listFiltered(f)));
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void clearFilters() {
        accountFilterField.clear();
        fromPicker.setValue(null);
        toPicker.setValue(null);
        typeCombo.getSelectionModel().clearSelection();
        try {
            table.setItems(FXCollections.observableArrayList(app.getTransactionService().listSystemTransactions()));
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }
}
