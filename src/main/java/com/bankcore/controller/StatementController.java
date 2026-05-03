package com.bankcore.controller;

import com.bankcore.app.SessionContext;
import com.bankcore.dto.StatementExportOptions;
import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Account;
import com.bankcore.util.UiAlerts;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;

public class StatementController extends BaseController implements Refreshable {

    @FXML
    private ComboBox<Account> accountCombo;
    @FXML
    private DatePicker fromPicker;
    @FXML
    private DatePicker toPicker;
    @FXML
    private ComboBox<StatementExportOptions.StatementFormat> formatCombo;
    @FXML
    private Label hintLabel;

    @Override
    public void onShow() {
        try {
            Long cid = SessionContext.getCurrentUser().orElseThrow().getCustomerId();
            if (cid == null) {
                return;
            }
            var list = app.getAccountService().findAccountsForCustomer(cid);
            accountCombo.setItems(FXCollections.observableArrayList(list));
            accountCombo.setConverter(new StringConverter<>() {
                @Override
                public String toString(Account a) {
                    return a == null ? "" : a.getAccountNumber() + " (" + a.getCurrency() + ")";
                }

                @Override
                public Account fromString(String s) {
                    return null;
                }
            });
            formatCombo.setItems(FXCollections.observableArrayList(
                    StatementExportOptions.StatementFormat.values()));
            formatCombo.getSelectionModel().select(StatementExportOptions.StatementFormat.CSV);
            LocalDate today = LocalDate.now();
            fromPicker.setValue(today.withDayOfMonth(1));
            toPicker.setValue(today);
            if (!list.isEmpty()) {
                accountCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void export() {
        Account acc = accountCombo.getSelectionModel().getSelectedItem();
        if (acc == null) {
            UiAlerts.error("Validation", "Select account.");
            return;
        }
        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();
        if (from == null || to == null) {
            UiAlerts.error("Validation", "Select dates.");
            return;
        }
        var fmt = formatCombo.getSelectionModel().getSelectedItem();
        if (fmt == null) {
            return;
        }
        try {
            var data = app.getStatementService().buildStatement(acc.getId(), from, to);
            FileChooser ch = new FileChooser();
            ch.setTitle("Save statement");
            switch (fmt) {
                case CSV -> ch.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
                case TXT -> ch.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text", "*.txt"));
                case PDF -> ch.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
            }
            Stage st = (Stage) accountCombo.getScene().getWindow();
            java.io.File f = ch.showSaveDialog(st);
            if (f == null) {
                return;
            }
            Path p = f.toPath();
            app.getStatementService().export(data, new StatementExportOptions(acc.getId(), from, to, fmt), p);
            UiAlerts.info("Exported", p.toAbsolutePath().toString());
        } catch (BankCoreException e) {
            UiAlerts.error("Error", e.getMessage());
        } catch (Exception e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }
}
