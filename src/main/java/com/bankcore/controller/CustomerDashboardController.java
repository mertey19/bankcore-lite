package com.bankcore.controller;

import com.bankcore.app.SessionContext;
import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Account;
import com.bankcore.util.UiAlerts;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CustomerDashboardController extends BaseController implements Refreshable {

    @FXML
    private TableView<Account> accountsTable;
    @FXML
    private TableColumn<Account, String> colNumber;
    @FXML
    private TableColumn<Account, ?> colType;
    @FXML
    private TableColumn<Account, String> colBalance;
    @FXML
    private TableColumn<Account, ?> colCurrency;
    @FXML
    private TableColumn<Account, ?> colStatus;
    @FXML
    private ComboBox<Account> accountCombo;
    @FXML
    private TextField amountField;
    @FXML
    private Label actionMsg;

    @FXML
    private void initialize() {
        colNumber.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("accountType"));
        colBalance.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getBalance().toPlainString()));
        colCurrency.setCellValueFactory(new PropertyValueFactory<>("currency"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    @Override
    public void onShow() {
        actionMsg.setVisible(false);
        try {
            Long cid = SessionContext.getCurrentUser().orElseThrow().getCustomerId();
            if (cid == null) {
                return;
            }
            List<Account> list = app.getAccountService().findActiveAccountsForCustomer(cid);
            accountsTable.setItems(FXCollections.observableArrayList(list));
            accountCombo.setItems(FXCollections.observableArrayList(list));
            accountCombo.setConverter(new StringConverter<>() {
                @Override
                public String toString(Account a) {
                    return a == null ? "" : a.getAccountNumber() + " (" + a.getAccountType() + ")";
                }

                @Override
                public Account fromString(String s) {
                    return null;
                }
            });
            if (!list.isEmpty()) {
                accountCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void deposit() {
        run(true);
    }

    @FXML
    private void withdraw() {
        run(false);
    }

    private void run(boolean deposit) {
        actionMsg.setVisible(false);
        Account acc = accountCombo.getSelectionModel().getSelectedItem();
        if (acc == null) {
            msg("Select account.");
            return;
        }
        try {
            BigDecimal amt = new BigDecimal(amountField.getText().trim());
            if (deposit) {
                app.getTransactionService().deposit(acc.getId(), amt, "Deposit");
            } else {
                app.getTransactionService().withdraw(acc.getId(), amt, "Withdrawal");
            }
            UiAlerts.info("OK", "Done.");
            onShow();
        } catch (BankCoreException e) {
            msg(e.getMessage());
        } catch (Exception e) {
            msg("Invalid amount.");
        }
    }

    private void msg(String m) {
        actionMsg.setText(m);
        actionMsg.setVisible(true);
        actionMsg.setManaged(true);
    }
}
