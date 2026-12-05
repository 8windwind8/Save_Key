package org.example.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.service.VaultService;
import org.example.stores.ValutEntry;

import java.util.List;

public class MainView {
    private final Stage stage;
    private final VaultService vaultService;

    public MainView(Stage stage, VaultService vaultService) {
        this.stage = stage;
        this.vaultService = vaultService;
    }

    public void show() {
        Label titleLabel = new Label("我的密码本");
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TableView<ValutEntry> entryTable = new TableView<>();

        TableColumn<ValutEntry, String> titleCol = new TableColumn<>("网站");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(120);

        TableColumn<ValutEntry, String> userCol = new TableColumn<>("账号");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userCol.setPrefWidth(150);

        TableColumn<ValutEntry, String> passCol = new TableColumn<>("密码");

        passCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("********"));
        passCol.setPrefWidth(120);

        entryTable.getColumns().addAll(titleCol, userCol, passCol);
        entryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        entryTable.setPlaceholder(new Label("暂无条目，点击下方“新增条目”开始"));


        List<ValutEntry> allEntries = vaultService.findAll();
        entryTable.getItems().addAll(allEntries);

        TextField searchField = new TextField();
        searchField.setPromptText("搜索网站或账号...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(entryTable, allEntries, newVal));

        Button addBtn = new Button("新增条目");
        Button viewBtn = new Button("查看密码");
        Button deleteBtn = new Button("删除条目");

        addBtn.setTooltip(new Tooltip("向密码本中新增一条记录"));
        viewBtn.setTooltip(new Tooltip("查看选中条目的明文密码"));
        deleteBtn.setTooltip(new Tooltip("删除选中的条目"));
        deleteBtn.setStyle("-fx-text-fill: #c0392b;");

        for (Button btn : new Button[]{addBtn, viewBtn, deleteBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btn, Priority.ALWAYS);
        }
        Button exportBtn = new Button("导出备份");
        Button importBtn = new Button("导入备份");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(addBtn, viewBtn, deleteBtn,exportBtn,importBtn);

        viewBtn.disableProperty().bind(entryTable.getSelectionModel().selectedItemProperty().isNull());
        deleteBtn.disableProperty().bind(entryTable.getSelectionModel().selectedItemProperty().isNull());

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        VBox.setVgrow(entryTable, Priority.ALWAYS);
        root.getChildren().addAll(titleLabel, searchField, entryTable, buttonBox);


        Scene scene = new Scene(root, 600, 450);
        stage.setTitle("密码本主界面");
        stage.setScene(scene);
        stage.show();

        addBtn.setOnAction(e -> {

            new AddEntryDialog(vaultService, () -> {

                allEntries.clear();
                allEntries.addAll(vaultService.findAll());
                applyFilter(entryTable, allEntries, searchField.getText());
            }).show();
        });

        viewBtn.setOnAction(e -> {
            ValutEntry selectedEntry = entryTable.getSelectionModel().getSelectedItem();

            if (selectedEntry == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("警告");
                alert.setHeaderText("请选择要查看的条目");
                alert.showAndWait();
                return;
            }
            ButtonType copyBtn=new ButtonType("复制密码",ButtonBar.ButtonData.OK_DONE);

            try {
                String password = vaultService.getDecryptedPasswordById(selectedEntry.getId());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("密码明文");
                alert.setHeaderText("网站：" + selectedEntry.getTitle());
                TextArea textArea = new TextArea(password);
                textArea.setEditable(false);
                textArea.setWrapText(true);
                alert.getDialogPane().getButtonTypes().add(copyBtn);

                alert.getDialogPane().setContent(textArea);


                alert.showAndWait().ifPresent(buttonType -> {
                    if (buttonType == copyBtn) {

                        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
                        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
                        content.putString(password);
                        clipboard.setContent(content);
                        Alert alert2=new Alert(Alert.AlertType.INFORMATION);
                        alert2.setTitle("复制成功");
                        alert2.setHeaderText("密码已复制到剪贴板！");
                        alert2.showAndWait();
                    }
                });
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("解密失败");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }


        });

        deleteBtn.setOnAction(e -> {
            ValutEntry selectedEntry = entryTable.getSelectionModel().getSelectedItem();
            if (selectedEntry == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("警告");
                alert.setHeaderText("请选择要删除的条目");
                alert.showAndWait();
                return;
            }
            try {
                Alert alert=new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("确认删除");
                alert.setHeaderText("确认删除选中条目吗？");
                alert.showAndWait();
                if(alert.getResult()!=ButtonType.OK)
                {
                    return;
                }
                vaultService.deleteEntry(selectedEntry.getId());
                allEntries.remove(selectedEntry);
                applyFilter(entryTable, allEntries, searchField.getText());
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("删除失败");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        });



        importBtn.setOnAction(e -> {

            TextInputDialog passwordDialog = new TextInputDialog();
            passwordDialog.setTitle("导入备份");
            passwordDialog.setHeaderText("请输入该备份文件的密码");
            passwordDialog.setContentText("备份密码:");

            passwordDialog.showAndWait().ifPresent(password -> {
                if (password.isEmpty()) {
                    new Alert(Alert.AlertType.WARNING, "备份密码不能为空！").showAndWait();
                    return;
                }


                javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                fileChooser.setTitle("选择加密备份文件");
                fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("加密备份文件", "*.enc"));
                java.io.File file = fileChooser.showOpenDialog(stage);

                if (file != null) {
                    try {

                        vaultService.importEncryptedData(file.getAbsolutePath(), password);


                        new Alert(Alert.AlertType.INFORMATION, "备份导入成功！").showAndWait();


                        if (allEntries != null) {
                            allEntries.clear();
                            allEntries.addAll(vaultService.findAll());
                            entryTable.getItems().clear();
                            entryTable.getItems().addAll(allEntries);
                        }

                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
                    }
                }
            });
        });




        exportBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("导出备份");
            dialog.setHeaderText("请设置一个备份密码\n(跨设备还原时需要输入此密码)");
            dialog.setContentText("备份密码:");

            dialog.showAndWait().ifPresent(password -> {
                if (password.isEmpty()) return;
                javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                fileChooser.setInitialFileName("vault_backup.enc");
                java.io.File file = fileChooser.showSaveDialog(stage);
                if (file != null) {
                    try {
                        vaultService.exportEncryptedData(file.getAbsolutePath(), password);
                        new Alert(Alert.AlertType.INFORMATION, "备份导出成功！").showAndWait();
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
                    }
                }
            });
        });


    }


    private void applyFilter(TableView<ValutEntry> entryTable, List<ValutEntry> allEntries, String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        if (k.isEmpty()) {
            entryTable.getItems().setAll(allEntries);
            return;
        }
        entryTable.getItems().setAll(allEntries.stream()
                .filter(e -> (e.getTitle() != null && e.getTitle().toLowerCase().contains(k))
                        || (e.getUsername() != null && e.getUsername().toLowerCase().contains(k)))
                .toList());
    }
}