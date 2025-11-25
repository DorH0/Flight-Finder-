package com.hit.client.view;

import com.hit.IDao.IDao;
import com.hit.IDao.MyDMFileImpl;
import com.hit.dm.DataModels;
import com.hit.client.utils.FlightUtils;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;

public class FlightListScreen extends Application {

    private IDao<DataModels> flightDao = new MyDMFileImpl<>("flights.txt");
    private IDao<DataModels> savedFlightDao = new MyDMFileImpl<>("saved_flights.bin");

    @Override
    public void start(Stage primaryStage) throws IOException {
        List<DataModels> flights = flightDao.getAll();
        if (flights.isEmpty()) {
            flights = FlightUtils.generateRandomFlights(10);
            for (DataModels flight : flights) {
                flightDao.save(flight);
            }
        }

        TableView<DataModels> tableView = new TableView<>();
        tableView.setPrefWidth(600);

        TableColumn<DataModels, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFlightId()));
        idColumn.setPrefWidth(80);

        TableColumn<DataModels, String> originColumn = new TableColumn<>("Origin");
        originColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrigin()));
        originColumn.setPrefWidth(100);

        TableColumn<DataModels, String> destColumn = new TableColumn<>("Destination");
        destColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDestination()));
        destColumn.setPrefWidth(100);

        TableColumn<DataModels, String> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.2f", cell.getValue().getPrice()))
        );
        priceColumn.setPrefWidth(100);

        tableView.getColumns().addAll(idColumn, originColumn, destColumn, priceColumn);
        tableView.setItems(FXCollections.observableArrayList(flights));

        Button saveButton = new Button("Save Flight");
        saveButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                savedFlightDao.save(selected);
                tableView.getItems().remove(selected);
                showInfoDialog("Saved", "Flight saved to binary file.");
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        Button deleteButton = new Button("Delete Flight");
        deleteButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                flightDao.delete(selected);
                tableView.getItems().remove(selected);
                showInfoDialog("Deleted", "Flight deleted from main menu.");
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        Button getButton = new Button("Get Selected");
        getButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showInfoDialog("Flight Info",
                        "ID: " + selected.getFlightId() + "\n" +
                                "From: " + selected.getOrigin() + "\n" +
                                "To: " + selected.getDestination() + "\n" +
                                "Price: $" + String.format("%.2f", selected.getPrice()) + "\n" +
                                "Duration: " + selected.getDuration() + " hours");
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        Button savedFlightsButton = new Button("Saved Flights");
        savedFlightsButton.setOnAction(e -> {
            try {
                new SavedFlightsScreen(tableView).start(new Stage());
            } catch (IOException ex) {
                showErrorDialog("Error", "Failed to open Saved Flights screen: " + ex.getMessage());
            }
        });

        HBox buttonBox = new HBox(10, saveButton, deleteButton, getButton, savedFlightsButton);
        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setBottom(buttonBox);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Flight Finder - Main Menu");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showInfoDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}