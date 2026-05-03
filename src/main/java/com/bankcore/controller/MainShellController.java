package com.bankcore.controller;

import com.bankcore.app.SessionContext;
import com.bankcore.model.Role;
import com.bankcore.util.UiAlerts;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

public class MainShellController extends BaseController {

    @FXML
    private VBox adminNav;
    @FXML
    private VBox customerNav;
    @FXML
    private StackPane contentPane;
    @FXML
    private Label userLabel;
    @FXML
    private Label roleLabel;
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void initNav() {
        var u = SessionContext.getCurrentUser().orElseThrow();
        userLabel.setText(u.getUsername());
        roleLabel.setText(u.getRole().name());
        if (u.getRole() == Role.ADMIN) {
            adminNav.setVisible(true);
            adminNav.setManaged(true);
            customerNav.setVisible(false);
            customerNav.setManaged(false);
            show("admin_dashboard.fxml");
        } else {
            adminNav.setVisible(false);
            adminNav.setManaged(false);
            customerNav.setVisible(true);
            customerNav.setManaged(true);
            show("customer_dashboard.fxml");
        }
    }

    @FXML
    private void aDash() {
        show("admin_dashboard.fxml");
    }

    @FXML
    private void aCust() {
        show("customer_management.fxml");
    }

    @FXML
    private void aAcc() {
        show("account_management.fxml");
    }

    @FXML
    private void aTrx() {
        show("system_transactions.fxml");
    }

    @FXML
    private void cDash() {
        show("customer_dashboard.fxml");
    }

    @FXML
    private void cXfer() {
        show("transfer.fxml");
    }

    @FXML
    private void cHist() {
        show("transaction_history.fxml");
    }

    @FXML
    private void cStmt() {
        show("statement.fxml");
    }

    @FXML
    private void logout() {
        if (!UiAlerts.confirm("Logout", "Sign out?")) {
            return;
        }
        SessionContext.clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            LoginController lc = loader.getController();
            lc.setAppContext(app);
            lc.setStage(stage);
            Scene sc = new Scene(root, 520, 440);
            sc.getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());
            stage.setScene(sc);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void show(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxml));
            Parent node = loader.load();
            Object ctl = loader.getController();
            if (ctl instanceof AppContextAware aware) {
                aware.setAppContext(app);
            }
            if (ctl instanceof Refreshable r) {
                r.onShow();
            }
            contentPane.getChildren().setAll(node);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
