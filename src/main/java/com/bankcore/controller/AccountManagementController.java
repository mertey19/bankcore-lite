package com.bankcore.controller;

import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Account;
import com.bankcore.model.AccountType;
import com.bankcore.model.Customer;
import com.bankcore.util.UiAlerts;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.sql.SQLException;

public class AccountManagementController extends BaseController implements Refreshable {

    @FXML
    private TextField searchField;
    @FXML
    private TableView<Account> table;
    @FXML
    private TableColumn<Account, String> colNumber;
    @FXML
    private TableColumn<Account, Long> colCustId;
    @FXML
    private TableColumn<Account, ?> colType;
    @FXML
    private TableColumn<Account, String> colBalance;
    @FXML
    private TableColumn<Account, ?> colCurrency;
    @FXML
    private TableColumn<Account, ?> colStatus;
    @FXML
    private ComboBox<Customer> customerCombo;
    @FXML
    private ComboBox<AccountType> typeCombo;
    @FXML
    private TextField currencyField;

    @FXML
    private void initialize() {
        colNumber.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        colCustId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colType.setCellValueFactory(new PropertyValueFactory<>("accountType"));
        colBalance.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getBalance().toPlainString()));
        colCurrency.setCellValueFactory(new PropertyValueFactory<>("currency"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        typeCombo.setItems(FXCollections.observableArrayList(AccountType.values()));
        typeCombo.getSelectionModel().select(AccountType.CHECKING);
        currencyField.setText("USD");
    }

    @Override
    public void onShow() {
        loadCustomers();
        showAll();
    }

    private void loadCustomers() {
        try {
            var list = app.getCustomerService().listAll();
            customerCombo.setItems(FXCollections.observableArrayList(list));
            customerCombo.setConverter(new StringConverter<>() {
                @Override
                public String toString(Customer c) {
                    return c == null ? "" : c.getId() + " - " + c.getFullName();
                }

                @Override
                public Customer fromString(String s) {
                    return null;
                }
            });
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void search() {
        try {
            table.setItems(FXCollections.observableArrayList(
                    app.getAccountService().searchAccounts(searchField.getText())));
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void showAll() {
        try {
            table.setItems(FXCollections.observableArrayList(app.getAccountService().listAllAccounts()));
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void create() {
        Customer c = customerCombo.getSelectionModel().getSelectedItem();
        if (c == null) {
            UiAlerts.error("Validation", "Pick customer.");
            return;
        }
        try {
            app.getAccountService().createAccount(c.getId(), typeCombo.getSelectionModel().getSelectedItem(),
                    currencyField.getText());
            UiAlerts.info("OK", "Account created.");
            showAll();
        } catch (BankCoreException e) {
            UiAlerts.error("Error", e.getMessage());
        } catch (SQLException e) {
            UiAlerts.error("DB", e.getMessage());
        }
    }

    @FXML
    private void freeze() {
        Account a = table.getSelectionModel().getSelectedItem();
        if (a == null) {
            UiAlerts.error("Selection", "Select row.");
            return;
        }
        try {
            app.getAccountService().freeze(a.getId());
            UiAlerts.info("OK", "Frozen.");
            showAll();
        } catch (Exception e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void unfreeze() {
        Account a = table.getSelectionModel().getSelectedItem();
        if (a == null) {
            UiAlerts.error("Selection", "Select row.");
            return;
        }
        try {
            app.getAccountService().unfreeze(a.getId());
            UiAlerts.info("OK", "Active.");
            showAll();
        } catch (Exception e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void closeAcc() {
        Account a = table.getSelectionModel().getSelectedItem();
        if (a == null) {
            UiAlerts.error("Selection", "Select row.");
            return;
        }
        if (!UiAlerts.confirm("Close", "Close account " + a.getAccountNumber() + "? Balance must be zero.")) {
            return;
        }
        try {
            app.getAccountService().closeAccount(a.getId());
            UiAlerts.info("OK", "Closed.");
            showAll();
        } catch (BankCoreException e) {
            UiAlerts.error("Cannot close", e.getMessage());
        } catch (Exception e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }
}
