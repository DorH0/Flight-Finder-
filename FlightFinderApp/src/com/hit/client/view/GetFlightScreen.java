package com.hit.client.view;

import com.hit.IDao.IDao;
import com.hit.IDao.MyDMFileImpl;
import com.hit.dm.DataModels;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class GetFlightScreen extends Application {

    private final IDao<DataModels> flightDao = new MyDMFileImpl<>("saved_flights.bin");
    private final TableView<DataModels> mainMenuTable;

    public GetFlightScreen(TableView<DataModels> mainMenuTable) {
        this.mainMenuTable = mainMenuTable;
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        List<DataModels> savedFlights = flightDao.getAll();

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
        tableView.setItems(FXCollections.observableArrayList(savedFlights));

        Button loadButton = new Button("Load Flight");
        loadButton.setOnAction(e -> {
            DataModels selectedFlight = tableView.getSelectionModel().getSelectedItem();
            if (selectedFlight != null) {
                showConfirmationDialog("Load Flight", "Are you sure you want to load this flight?", () -> {
                    flightDao.delete(selectedFlight);
                    tableView.getItems().remove(selectedFlight);
                    mainMenuTable.getItems().add(selectedFlight);
                    showInfoDialog("Flight Loaded", "Flight loaded to main menu.");
                });
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        Button deleteButton = new Button("Delete Saved Flight");
        deleteButton.setOnAction(e -> {
            DataModels selectedFlight = tableView.getSelectionModel().getSelectedItem();
            if (selectedFlight != null) {
                showConfirmationDialog("Delete Flight", "Are you sure you want to delete this flight?", () -> {
                    flightDao.delete(selectedFlight);
                    tableView.getItems().remove(selectedFlight);
                    showInfoDialog("Flight Deleted", "Saved flight deleted successfully.");
                });
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        VBox layout = new VBox(10, tableView, loadButton, deleteButton);
        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setTitle("Saved Flights");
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

    private void showConfirmationDialog(String title, String message, Runnable callback) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            callback.run();
        }
    }
}