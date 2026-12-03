package org.example.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.service.VaultService;
import org.example.stores.DatabaseManager;
import org.example.stores.MetaDao;

import java.awt.*;

public class VaultApp extends Application {
    private final VaultService vaultService = new VaultService();

    private boolean isFirstTime;


    @Override
    public void start(Stage primaryStage) throws Exception {
        DatabaseManager.initialize();
        primaryStage.setTitle("密码本-登录");

        MetaDao metaDao = new MetaDao();
        isFirstTime = !metaDao.hasMeta();

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        javafx.scene.control.Label titleLabel = new javafx.scene.control.Label("欢迎使用密码本");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label pwdLabel = new Label(isFirstTime?"请设置密码":"请填写登录密码:");
        PasswordField pwdField = new PasswordField();
        pwdField.setPromptText("请填写登录密码");
        pwdField.setMinWidth(250);

        javafx.scene.control.Button actionBtn = new javafx.scene.control.Button();


        actionBtn.setText(isFirstTime?"设置密码":"登录");

        actionBtn.setStyle("-fx-font-size: 14px; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand;");
        actionBtn.setPrefWidth(150);

        actionBtn.setOnAction(event -> {

                String masterPassword = pwdField.getText();
                if(masterPassword.isEmpty())
                {
                    showAlert(Alert.AlertType.WARNING,"警告","主密码不能为空");
                    return;
                }

                try{
                    if(isFirstTime)
                    {

                        vaultService.init(masterPassword);
                        showAlert(Alert.AlertType.INFORMATION,"成功","密码设置成功");
                        isFirstTime = false;
                        actionBtn.setText("登录");

                        pwdField.setText("请填写登录密码");

                    }
                    else{
                        boolean success = vaultService.unlock(masterPassword);
                        if(success)
                        {
                           new MainView(primaryStage,vaultService).show();

                        }
                        else{
                            showAlert(Alert.AlertType.WARNING,"警告","密码错误");
                            pwdField.clear();
                        }
                    }



                }catch (Exception e)
                {
                    showAlert(Alert.AlertType.ERROR, "系统错误", e.getMessage());
                }
        });

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.getChildren().addAll(titleLabel, pwdLabel, pwdField, actionBtn);

        Scene scene = new Scene(root, 400, 300);
        primaryStage.setTitle("Java 密码管理器");
        primaryStage.setScene(scene);
        primaryStage.show();









    }
    private void showAlert(Alert.AlertType alertType,String title,String content)
    {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}