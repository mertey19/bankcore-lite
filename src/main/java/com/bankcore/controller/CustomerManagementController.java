package com.bankcore.controller;

import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Customer;
import com.bankcore.model.CustomerStatus;
import com.bankcore.util.UiAlerts;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class CustomerManagementController extends BaseController implements Refreshable {

    @FXML
    private TextField searchField;
    @FXML
    private TableView<Customer> table;
    @FXML
    private TableColumn<Customer, Long> colId;
    @FXML
    private TableColumn<Customer, String> colName;
    @FXML
    private TableColumn<Customer, String> colEmail;
    @FXML
    private TableColumn<Customer, String> colPhone;
    @FXML
    private TableColumn<Customer, String> colNid;
    @FXML
    private TableColumn<Customer, ?> colStatus;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField nationalIdField;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox<CustomerStatus> statusCombo;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getFullName()));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colNid.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCombo.setItems(FXCollections.observableArrayList(CustomerStatus.values()));
        statusCombo.getSelectionModel().select(CustomerStatus.ACTIVE);
    }

    @Override
    public void onShow() {
        showAll();
    }

    @FXML
    private void search() {
        try {
            table.setItems(FXCollections.observableArrayList(app.getCustomerService().search(searchField.getText())));
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void showAll() {
        try {
            table.setItems(FXCollections.observableArrayList(app.getCustomerService().listAll()));
        } catch (SQLException e) {
            UiAlerts.error("Error", e.getMessage());
        }
    }

    @FXML
    private void create() {
        Customer c = new Customer();
        c.setFirstName(firstNameField.getText());
        c.setLastName(lastNameField.getText());
        c.setEmail(emailField.getText());
        c.setPhone(phoneField.getText());
        c.setNationalId(nationalIdField.getText());
        c.setStatus(statusCombo.getSelectionModel().getSelectedItem());
        try {
            app.getCustomerService().createCustomer(c, usernameField.getText(), passwordField.getText());
            UiAlerts.info("OK", "Customer created.");
            firstNameField.clear();
            lastNameField.clear();
            emailField.clear();
            phoneField.clear();
            nationalIdField.clear();
            usernameField.clear();
            passwordField.clear();
            showAll();
        } catch (BankCoreException e) {
            UiAlerts.error("Validation", e.getMessage());
        } catch (SQLException e) {
            UiAlerts.error("DB", e.getMessage());
        }
    }
}
