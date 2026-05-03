package com.bankcore.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

public class AdminDashboardController extends BaseController implements Refreshable {

    private static final Logger log = LoggerFactory.getLogger(AdminDashboardController.class);

    @FXML
    private Label customerCountLabel;
    @FXML
    private Label accountCountLabel;
    @FXML
    private Label trxCountLabel;

    @Override
    public void onShow() {
        try {
            customerCountLabel.setText(String.valueOf(app.getCustomerService().listAll().size()));
            accountCountLabel.setText(String.valueOf(app.getAccountService().listAllAccounts().size()));
            trxCountLabel.setText(String.valueOf(app.getTransactionService().listSystemTransactions().size()));
        } catch (SQLException e) {
            log.error("dash", e);
            customerCountLabel.setText("?");
            accountCountLabel.setText("?");
            trxCountLabel.setText("?");
        }
    }
}
