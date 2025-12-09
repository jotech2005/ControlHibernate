package com.controlhibernate.ui;

import com.controlhibernate.persistence.TimeEntryRepository;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Map;

public class StatsView {
    private final TimeEntryRepository repository;
    private final PieChart personChart = new PieChart();
    private final Label dayTotals = new Label();
    private final LineChart<String, Number> trendChart;

    public StatsView(TimeEntryRepository repository) {
        this.repository = repository;
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Fecha");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Minutos (estilo trading)");
        trendChart = new LineChart<>(xAxis, yAxis);
        trendChart.setCreateSymbols(true);
        trendChart.setLegendVisible(false);
        refresh();
    }

    public Node getView() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(12));

        Label title = new Label("Tiempo total por persona");
        BorderPane chartPane = new BorderPane(personChart);
        chartPane.setPrefHeight(400);

        Label dayTitle = new Label("Tiempo total por día");
        Button refresh = new Button("Actualizar");
        refresh.setOnAction(e -> refresh());

        box.getChildren().addAll(title, chartPane, dayTitle, dayTotals, trendChart, refresh);
        return box;
    }

    public void refresh() {
        Map<String, Long> totalsByPerson = repository.totalMinutesPerPerson();
        personChart.setData(FXCollections.observableArrayList(
                totalsByPerson.entrySet().stream()
                        .map(e -> new PieChart.Data(e.getKey() + " (" + e.getValue() + "m)", e.getValue()))
                        .toList()
        ));

        Map<LocalDate, Long> totalsByDay = repository.totalMinutesPerDay();
        if (totalsByDay.isEmpty()) {
            dayTotals.setText("Sin datos");
            trendChart.setData(FXCollections.emptyObservableList());
        } else {
            StringBuilder sb = new StringBuilder();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            totalsByDay.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        sb.append(entry.getKey()).append(": ").append(entry.getValue()).append(" min; ");
                        series.getData().add(new XYChart.Data<>(entry.getKey().toString(), entry.getValue()));
                    });
            dayTotals.setText(sb.toString());
            trendChart.setData(FXCollections.observableArrayList(series));
        }
    }
}
