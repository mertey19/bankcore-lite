package com.bankcore.controller;

import com.bankcore.app.SessionContext;
import com.bankcore.exception.AuthenticationException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void handleLogin() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        try {
            var r = app.getAuthService().login(usernameField.getText(), passwordField.getText());
            SessionContext.setCurrentUser(r.user());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_shell.fxml"));
            Parent root = loader.load();
            MainShellController shell = loader.getController();
            shell.setAppContext(app);
            shell.setStage(stage);
            shell.initNav();
            Scene sc = new Scene(root, 1150, 750);
            sc.getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());
            stage.setScene(sc);
        } catch (AuthenticationException e) {
            err(e.getMessage());
        } catch (SQLException e) {
            log.error("DB", e);
            err("System error.");
        } catch (IOException e) {
            log.error("FXML", e);
            err("Could not open main window.");
        }
    }

    private void err(String m) {
        errorLabel.setText(m);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
