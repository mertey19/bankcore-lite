package com.bankcore.controller;

import com.bankcore.app.SessionContext;
import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Account;
import com.bankcore.util.UiAlerts;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;

public class TransferController extends BaseController implements Refreshable {

    @FXML
    private ComboBox<Account> fromCombo;
    @FXML
    private TextField toAccountNumberField;
    @FXML
    private TextField amountField;
    @FXML
    private TextField descriptionField;
    @FXML
    private Label msg;

    @Override
    public void onShow() {
        msg.setVisible(false);
        try {
            Long cid = SessionContext.getCurrentUser().orElseThrow().getCustomerId();
            if (cid == null) {
                return;
            }
            var list = app.getAccountService().findActiveAccountsForCustomer(cid);
            fromCombo.setItems(FXCollections.observableArrayList(list));
            fromCombo.setConverter(new StringConverter<>() {
                @Override
                public String toString(Account a) {
                    return a == null ? "" : a.getAccountNumber() + " (" + a.getCurrency() + ")";
                }

                @Override
                public Account fromString(String s) {
                    return null;
                }
            });
            if (!list.isEmpty()) {
                fromCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void transfer() {
        msg.setVisible(false);
        Account from = fromCombo.getSelectionModel().getSelectedItem();
        if (from == null) {
            show("Select source.");
            return;
        }
        BigDecimal amt;
        try {
            amt = new BigDecimal(amountField.getText().trim());
        } catch (Exception e) {
            show("Invalid amount.");
            return;
        }
        String toNum = toAccountNumberField.getText().trim();
        if (toNum.isEmpty()) {
            show("Enter recipient account number.");
            return;
        }
        try {
            Account to = app.getAccountService().findByAccountNumber(toNum);
            if (to == null) {
                show("Recipient not found.");
                return;
            }
            if (!UiAlerts.confirm("Confirm", "Transfer " + amt + " from " + from.getAccountNumber()
                    + " to " + to.getAccountNumber() + "?")) {
                return;
            }
            String d = descriptionField.getText().trim();
            app.getTransactionService().transfer(from.getId(), to.getId(), amt, d.isEmpty() ? null : d);
            UiAlerts.info("OK", "Transfer completed.");
            amountField.clear();
            descriptionField.clear();
            onShow();
        } catch (BankCoreException e) {
            show(e.getMessage());
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    private void show(String m) {
        msg.setText(m);
        msg.setVisible(true);
        msg.setManaged(true);
    }
}
