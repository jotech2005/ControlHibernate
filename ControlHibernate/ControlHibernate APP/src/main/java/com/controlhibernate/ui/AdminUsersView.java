package com.controlhibernate.ui;

import com.controlhibernate.service.UserService;
import com.controlhibernate.service.ReportService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.LocalDate;

public class AdminUsersView {
    private final UserService userService;
    private final ReportService reportService;
    private final TextField userField = new TextField();
    private final PasswordField passField = new PasswordField();
    private final ComboBox<String> roleCombo = new ComboBox<>();
    private final Label status = new Label();
    private final Label crudStatus = new Label();
    private final TableView<com.controlhibernate.model.AppUser> table = new TableView<>();
    private final DatePicker fromDate = new DatePicker();
    private final DatePicker toDate = new DatePicker();
    private final Label reportStatus = new Label();

    public AdminUsersView(UserService userService, ReportService reportService) {
        this.userService = userService;
        this.reportService = reportService;
        roleCombo.getItems().addAll("ADMIN", "USER");
        roleCombo.getSelectionModel().select("USER");
        buildTable();
        refresh();
    }

    public Node getView() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(12);
        grid.setVgap(10);

        grid.add(new Label("Nuevo usuario"), 0, 0, 2, 1);

        grid.add(new Label("Usuario"), 0, 1);
        grid.add(userField, 1, 1);

        grid.add(new Label("Contrasena"), 0, 2);
        grid.add(passField, 1, 2);

        grid.add(new Label("Rol"), 0, 3);
        grid.add(roleCombo, 1, 3);

        Button addBtn = new Button("Crear usuario");
        addBtn.setOnAction(e -> crear());
        Button deleteBtn = new Button("Eliminar");
        deleteBtn.setOnAction(e -> eliminar());

        HBox actions = new HBox(10, addBtn, deleteBtn, status, crudStatus);
        actions.setAlignment(Pos.CENTER_LEFT);
        grid.add(actions, 0, 4, 2, 1);

        // Reportes PDF
        grid.add(new Label("Informe (PDF) por rango de fechas"), 0, 5, 2, 1);
        fromDate.setPromptText("Desde");
        toDate.setPromptText("Hasta");
        Button reportBtn = new Button("Generar PDF");
        reportBtn.setOnAction(e -> generarInforme());
        HBox reportBox = new HBox(10, new Label("Desde"), fromDate, new Label("Hasta"), toDate, reportBtn, reportStatus);
        reportBox.setAlignment(Pos.CENTER_LEFT);
        grid.add(reportBox, 0, 6, 2, 1);

        grid.add(new Label("Usuarios (ultimo creado primero en la lista)"), 0, 7, 2, 1);
        grid.add(table, 0, 8, 2, 1);
        table.setPrefHeight(250);

        return grid;
    }

    private void crear() {
        String u = userField.getText().trim();
        String p = passField.getText();
        String role = roleCombo.getValue();
        var error = userService.addUser(u, p, role);
        if (error.isPresent()) {
            status.setText(error.get());
        } else {
            status.setText("Usuario creado: " + u + " (" + role + ")");
            passField.clear();
            refresh();
        }
    }

    private void generarInforme() {
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();
        if (from == null || to == null) {
            reportStatus.setText("Selecciona fechas desde/hasta");
            return;
        }
        if (to.isBefore(from)) {
            reportStatus.setText("La fecha 'hasta' no puede ser anterior a 'desde'");
            return;
        }
        try {
            var path = reportService.generate(from, to);
            reportStatus.setText("PDF generado: " + path.getFileName());
        } catch (Exception ex) {
            reportStatus.setText("Error al generar PDF: " + ex.getMessage());
        }
    }

    private void buildTable() {
        TableColumn<com.controlhibernate.model.AppUser, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<com.controlhibernate.model.AppUser, String> userCol = new TableColumn<>("Usuario");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<com.controlhibernate.model.AppUser, String> roleCol = new TableColumn<>("Rol");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

        TableColumn<com.controlhibernate.model.AppUser, LocalDateTime> createdCol = new TableColumn<>("Creado");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        createdCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        createdCol.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                setText(item.format(fmt));
            }
        });

        table.getColumns().addAll(idCol, userCol, roleCol, createdCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                userField.setText(newSel.getUsername());
                passField.clear();
                roleCombo.setValue(newSel.getRole());
            }
        });
    }

    private void refresh() {
        table.getItems().setAll(userService.listUsersLatestFirst());
    }

    private void eliminar() {
        String u = userField.getText().trim();
        if (u.isEmpty()) {
            crudStatus.setText("Selecciona un usuario");
            return;
        }
        var error = userService.deleteUser(u);
        if (error.isPresent()) {
            crudStatus.setText(error.get());
        } else {
            crudStatus.setText("Usuario eliminado: " + u);
            passField.clear();
            userField.clear();
            refresh();
        }
    }
}
