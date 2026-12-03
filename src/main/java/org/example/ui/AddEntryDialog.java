package org.example.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.service.VaultService;
import org.example.stores.ValutEntry;

public class AddEntryDialog {

    private final VaultService vaultService;
    private final Runnable onSuccessCallback;

    public AddEntryDialog(VaultService vaultService, Runnable onSuccessCallback) {
        this.vaultService = vaultService;
        this.onSuccessCallback = onSuccessCallback;
    }

    public void show() {
        Stage dialogStage = new Stage();
        dialogStage.setTitle("添加条目");
        dialogStage.initModality(Modality.APPLICATION_MODAL);


        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        PasswordField passwordField = new PasswordField();
        TextField usernameField = new TextField();
        Button generateBtn = new Button("生成密码");
        generateBtn.setStyle("-fx-font-size: 12px;");
        generateBtn.setOnAction(e -> {
            passwordField.setText(vaultService.generateRandomPassword(12));
        });
        titleField.setPromptText("输入网站名");
        passwordField.setPromptText("输入密码");
        usernameField.setPromptText("输入账号");
        HBox passwordBox = new HBox(5, passwordField, generateBtn);

        grid.add(new Label("网站名称:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("账号:"), 0, 1);
        grid.add(usernameField, 1, 1);
        grid.add(new Label("密码:"), 0, 2);
        grid.add(passwordBox, 1, 2);



        Button saveBtn = new Button("保存");
        Button cancelBtn = new Button("取消");
        saveBtn.setDefaultButton(true);
        cancelBtn.setCancelButton(true);
        saveBtn.setStyle("-fx-background-color: #2e86de; -fx-text-fill: white;");

        for (Button btn : new Button[]{saveBtn, cancelBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btn, Priority.ALWAYS);
        }

        HBox btnBox = new HBox(10, saveBtn, cancelBtn);
        btnBox.setAlignment(Pos.CENTER);
        grid.add(btnBox, 0, 3, 2, 1);

        saveBtn.setOnAction(e -> {
            String title = titleField.getText();
            String username = usernameField.getText();
            String plainPassword = passwordField.getText();
            String url = "";
            String note = "";
            if(title.isEmpty()||plainPassword.isEmpty()||username.isEmpty())
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("请填写完整信息");
                alert.showAndWait();
                return;
            }
            try{
                vaultService.addEntry(title, username, plainPassword, url, note);
                onSuccessCallback.run();
                dialogStage.close();
            }catch (Exception ex)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("添加失败");
                alert.showAndWait();
                return;
            }


        });
        cancelBtn.setOnAction(e -> dialogStage.close());

        Scene scene = new Scene(grid, 350, 250);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();


    }





}