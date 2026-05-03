package com.bankcore.app;

import com.bankcore.controller.LoginController;
import com.bankcore.repository.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BankCoreApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(BankCoreApp.class);

    @Override
    public void start(Stage stage) throws Exception {
        new DatabaseInitializer().initialize();
        AppContext ctx = new AppContext();
        FXMLLoader loader = new FXMLLoader(BankCoreApp.class.getResource("/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController ctrl = loader.getController();
        ctrl.setAppContext(ctx);
        ctrl.setStage(stage);
        Scene scene = new Scene(root, 520, 440);
        scene.getStylesheets().add(BankCoreApp.class.getResource("/styles/dark-theme.css").toExternalForm());
        stage.setTitle("BankCore Lite");
        stage.setScene(scene);
        stage.show();
        log.info("UI started");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
