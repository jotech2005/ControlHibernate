package com.controlhibernate.ui;

import com.controlhibernate.model.TimeEntry;
import com.controlhibernate.persistence.TimeEntryRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.Map;

public class GestionView {
    private final TimeEntryRepository repository;
    private final TableView<TimeEntry> table = new TableView<>();
    private final Label totalsLabel = new Label();

    public GestionView(TimeEntryRepository repository) {
        this.repository = repository;
        configureTable();
    }

    public Node getView() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(12));
        pane.setCenter(table);

        Button refresh = new Button("Recargar");
        refresh.setOnAction(e -> refresh());

        HBox bottom = new HBox(10, refresh, totalsLabel);
        bottom.setPadding(new Insets(10, 0, 0, 0));
        pane.setBottom(bottom);

        return pane;
    }

    private void configureTable() {
        TableColumn<TimeEntry, String> personCol = new TableColumn<>("Persona");
        personCol.setCellValueFactory(new PropertyValueFactory<>("person"));

        TableColumn<TimeEntry, String> typeCol = new TableColumn<>("Tipo");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<TimeEntry, LocalDate> dateCol = new TableColumn<>("Fecha");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<TimeEntry, String> entryCol = new TableColumn<>("Entrada");
        entryCol.setCellValueFactory(new PropertyValueFactory<>("entryTime"));

        TableColumn<TimeEntry, String> exitCol = new TableColumn<>("Salida");
        exitCol.setCellValueFactory(new PropertyValueFactory<>("exitTime"));

        TableColumn<TimeEntry, String> expectedEntryCol = new TableColumn<>("Debe entrar");
        expectedEntryCol.setCellValueFactory(new PropertyValueFactory<>("expectedEntryTime"));

        TableColumn<TimeEntry, String> statusCol = new TableColumn<>("Puntualidad");
        statusCol.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                TimeEntry te = (TimeEntry) getTableRow().getItem();
                if (te == null || te.getEntryTime() == null || te.getExpectedEntryTime() == null) {
                    setText("N/A");
                    setStyle("");
                    return;
                }
                boolean onTime = !te.getEntryTime().isAfter(te.getExpectedEntryTime());
                setText(onTime ? "A tiempo" : "Tarde");
                setStyle(onTime ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
            }
        });

        TableColumn<TimeEntry, String> weatherCol = new TableColumn<>("Clima");
        weatherCol.setCellValueFactory(new PropertyValueFactory<>("weatherDescription"));

        TableColumn<TimeEntry, String> durationCol = new TableColumn<>("Horas día");
        durationCol.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null) {
                    setText(null);
                    return;
                }
                TimeEntry te = (TimeEntry) getTableRow().getItem();
                if (te == null) {
                    setText(null);
                    return;
                }
                if (te.getExitTime() == null) {
                    setText("En curso");
                } else {
                    long mins = te.getDurationMinutes();
                    long hours = mins / 60;
                    long rem = mins % 60;
                    setText(String.format("%02d:%02d", hours, rem));
                }
            }
        });

        table.getColumns().addAll(personCol, typeCol, dateCol, expectedEntryCol, entryCol, exitCol, statusCol, weatherCol, durationCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    public void refresh() {
        ObservableList<TimeEntry> data = FXCollections.observableArrayList(repository.findAll());
        table.setItems(data);

        Map<LocalDate, Long> totalsByDay = repository.totalMinutesPerDay();
        if (!totalsByDay.isEmpty()) {
            StringBuilder sb = new StringBuilder("Total diario: ");
            totalsByDay.forEach((date, minutes) -> sb.append(date).append(" -> ").append(minutes).append(" min; "));
            totalsLabel.setText(sb.toString());
        } else {
            totalsLabel.setText("Sin fichajes aún");
        }
    }
}
