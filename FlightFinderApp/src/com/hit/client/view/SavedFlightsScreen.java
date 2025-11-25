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

public class SavedFlightsScreen extends Application {

    private final IDao<DataModels> flightDao = new MyDMFileImpl<>("saved_flights.bin");
    private final TableView<DataModels> mainMenuTable;

    public SavedFlightsScreen(TableView<DataModels> mainMenuTable) {
        this.mainMenuTable = mainMenuTable;
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        List<DataModels> savedFlights = flightDao.getAll();
        TableView<DataModels> tableView = new TableView<>();
        tableView.setItems(FXCollections.observableArrayList(savedFlights));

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

        // Load flights from file immediately
        Button loadButton = new Button("Load File");
        loadButton.setOnAction(e -> {
            List<DataModels> fileData = flightDao.getAll();
            if (fileData.isEmpty()) {
                showInfoDialog("No Data", "Binary file is empty.");
                return;
            }
            tableView.setItems(FXCollections.observableArrayList(fileData));
        });

        // Delete flight and move back to main menu
        Button deleteButton = new Button("Delete Saved Flight");
        deleteButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                flightDao.delete(selected);
                mainMenuTable.getItems().add(selected);
                tableView.getItems().remove(selected);
                showInfoDialog("Moved Back", "Flight moved to main menu.");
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
}