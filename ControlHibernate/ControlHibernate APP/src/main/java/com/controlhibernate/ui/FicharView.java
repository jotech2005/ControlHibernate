package com.controlhibernate.ui;

import com.controlhibernate.persistence.TimeEntryRepository;
import com.controlhibernate.service.UserService;
import com.controlhibernate.service.WeatherService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.time.LocalTime;

public class FicharView {
    private final TimeEntryRepository repository;
    private final WeatherService weatherService;
    private final UserService userService;

    private final TextField userField = new TextField();
    private final PasswordField passField = new PasswordField();
    private final Label statusLabel = new Label();
    private final Button entradaBtn = new Button("Fichar entrada");
    private final Button salidaBtn = new Button("Fichar salida");

    public FicharView(TimeEntryRepository repository, WeatherService weatherService, UserService userService) {
        this.repository = repository;
        this.weatherService = weatherService;
        this.userService = userService;
    }

    public Node getView() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(12);
        grid.setVgap(10);

        Label info = new Label("Usuario prueba: admin / admin123 o user01-user40 con Pass001-Pass040 (valido para fichar)");
        grid.add(info, 0, 0, 2, 1);

        grid.add(new Label("Usuario"), 0, 1);
        grid.add(userField, 1, 1);

        grid.add(new Label("Contraseña"), 0, 2);
        grid.add(passField, 1, 2);

        Label autoLabel = new Label("La fecha y hora se toman automáticamente al pulsar entrada/salida.");
        grid.add(autoLabel, 0, 3, 2, 1);

        entradaBtn.setOnAction(e -> marcarEntrada());
        salidaBtn.setOnAction(e -> marcarSalida());

        HBox actions = new HBox(10, entradaBtn, salidaBtn, statusLabel);
        actions.setAlignment(Pos.CENTER_LEFT);
        grid.add(actions, 0, 4, 2, 1);

        return grid;
    }

    private boolean credencialesValidas() {
        String user = userField.getText().trim();
        String pass = passField.getText();
        if (user.isEmpty()) {
            statusLabel.setText("Usuario requerido");
            return false;
        }
        if (!userService.isValid(user, pass)) {
            statusLabel.setText("Credenciales inválidas");
            return false;
        }
        return true;
    }

    private void marcarEntrada() {
        if (!credencialesValidas()) return;
        String user = userField.getText().trim();
        LocalDate date = LocalDate.now();
        LocalTime entryTime = LocalTime.now().withSecond(0).withNano(0);
        try {
            if (repository.hasOpenEntry(user, date)) {
                statusLabel.setText("Ya tienes una entrada abierta hoy; marca salida primero.");
                return;
            }
            String weather = weatherService.getWeather(date);
            repository.recordEntry(user, date, entryTime, weather);
            statusLabel.setText("Entrada registrada a las " + entryTime);
        } catch (Exception ex) {
            statusLabel.setText("Error: " + ex.getMessage());
        }
    }

    private void marcarSalida() {
        if (!credencialesValidas()) return;
        String user = userField.getText().trim();
        LocalDate date = LocalDate.now();
        LocalTime exitTime = LocalTime.now().withSecond(0).withNano(0);
        try {
            if (!repository.hasOpenEntry(user, date)) {
                statusLabel.setText("Primero debes fichar entrada hoy antes de marcar salida.");
                return;
            }
            repository.recordExit(user, date, exitTime);
            statusLabel.setText("Salida registrada a las " + exitTime);
        } catch (Exception ex) {
            statusLabel.setText("Error: " + ex.getMessage());
        }
    }
}
