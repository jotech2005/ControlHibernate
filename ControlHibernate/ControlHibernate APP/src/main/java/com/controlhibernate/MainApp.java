package com.controlhibernate;

import com.controlhibernate.persistence.TimeEntryRepository;
import com.controlhibernate.persistence.UserRepository;
import com.controlhibernate.service.AuthService;
import com.controlhibernate.service.ReportService;
import com.controlhibernate.service.UserService;
import com.controlhibernate.service.WeatherService;
import com.controlhibernate.ui.AdminUsersView;
import com.controlhibernate.ui.FicharView;
import com.controlhibernate.ui.GestionView;
import com.controlhibernate.ui.StatsView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        TimeEntryRepository repository = new TimeEntryRepository();
        UserRepository userRepository = new UserRepository();
        UserService userService = new UserService(userRepository);
        WeatherService weatherService = new WeatherService();
        ReportService reportService = new ReportService(repository);
        AuthService authService = new AuthService(userService);

        TabPane tabs = new TabPane();

        Tab ficharTab = new Tab("Fichar", new FicharView(repository, weatherService, userService).getView());
        ficharTab.setClosable(false);

        GestionView gestionView = new GestionView(repository);
        Tab gestionTab = new Tab("Gestión de fichajes", gestionView.getView());
        gestionTab.setClosable(false);

        Tab statsTab = new Tab("Estadísticas", new StatsView(repository).getView());
        statsTab.setClosable(false);

        Tab adminTab = new Tab("Usuarios", new AdminUsersView(userService, reportService).getView());
        adminTab.setClosable(false);

        tabs.getTabs().addAll(ficharTab, gestionTab, statsTab, adminTab);

        // Seguridad: historial, estadísticas y gestión de usuarios solo para admin
        gestionTab.setDisable(true);
        statsTab.setDisable(true);
        adminTab.setDisable(true);

        HBox loginBar = buildLoginBar(authService, gestionTab, statsTab, adminTab, gestionView);
        BorderPane root = new BorderPane();
        root.setTop(loginBar);
        root.setCenter(tabs);

        Scene scene = new Scene(root, 1000, 700);
        stage.setTitle("Control de Personal - ControlHibernate");
        stage.setScene(scene);
        stage.show();

        gestionView.refresh();
    }

    private HBox buildLoginBar(AuthService authService, Tab gestionTab, Tab statsTab, Tab adminTab, GestionView gestionView) {
        Label status = new Label("Admin requerido para historial, gráficos y usuarios");
        TextField userField = new TextField();
        userField.setPromptText("admin");
        userField.setPrefWidth(120);
        PasswordField passField = new PasswordField();
        passField.setPromptText("ADMIN123");
        passField.setPrefWidth(120);
        Label adminHint = new Label("Admin prueba: admin / ADMIN123");
        adminHint.setUnderline(true);
        Button loginBtn = new Button("Entrar admin");
        loginBtn.setOnAction(e -> {
            boolean ok = authService.isAdmin(userField.getText().trim(), passField.getText());
            if (ok) {
                gestionTab.setDisable(false);
                statsTab.setDisable(false);
                adminTab.setDisable(false);
                status.setText("Acceso admin concedido");
                passField.clear();
                gestionView.refresh();
            } else {
                status.setText("Credenciales inválidas");
            }
        });

        HBox bar = new HBox(10, new Label("Usuario:"), userField, new Label("Clave:"), passField, loginBtn, adminHint, status);
        bar.setPadding(new Insets(10));
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
