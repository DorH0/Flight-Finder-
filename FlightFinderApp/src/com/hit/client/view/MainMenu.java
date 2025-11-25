package com.hit.client.view;

import com.flight_finder.algo.IAlgoGraph;
import com.flight_finder.model.FlightGraph;
import com.hit.IDao.IDao;
import com.hit.IDao.MyDMFileImpl;
import com.hit.client.network.ClientHandler;
import com.hit.client.utils.FlightUtils;
import com.hit.dm.DataModels;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;

public class MainMenu extends Application {

    private List<DataModels> flights;

    @Override
    public void start(Stage primaryStage) {
        // Load flights from server
        flights = ClientHandler.loadAllFlights();
        if (flights.isEmpty()) {
            System.out.println("No flights found. Generating random flights...");
            flights = FlightUtils.generateRandomFlights(10); // Generate 10 random flights
            for (DataModels flight : flights) {
                ClientHandler.saveFlight(flight);
            }
        }

        // Table view setup
        TableView<DataModels> tableView = new TableView<>();
        tableView.setItems(FXCollections.observableArrayList(flights));

        // Define columns
        TableColumn<DataModels, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFlightId()));

        TableColumn<DataModels, String> originColumn = new TableColumn<>("Origin");
        originColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrigin()));

        TableColumn<DataModels, String> destColumn = new TableColumn<>("Destination");
        destColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDestination()));

        TableColumn<DataModels, String> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.2f", cell.getValue().getPrice()))
        );

        TableColumn<DataModels, Number> timeColumn = new TableColumn<>("Time");
        timeColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getDuration()));

        tableView.getColumns().addAll(idColumn, originColumn, destColumn, priceColumn, timeColumn);

        // Buttons
        Button saveButton = new Button("Save Flight");
        Button deleteButton = new Button("Delete Selected Flight");
        Button getButton = new Button("Get Selected Flight");
        Button exitButton = new Button("Exit");
        Button savedFlightsButton = new Button("Saved Flights");
        Button cheapestFlightButton = new Button("Cheapest Flight");
        Button shortestFlightButton = new Button("Shortest Flight");

        // Style buttons
        saveButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        deleteButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        getButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        exitButton.setStyle("-fx-background-color: #555; -fx-text-fill: white;");
        savedFlightsButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        cheapestFlightButton.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");
        shortestFlightButton.setStyle("-fx-background-color: #009688; -fx-text-fill: white;");

        // Event handlers
        saveButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                IDao<DataModels> savedDao = new MyDMFileImpl<>("saved_flights.bin");
                savedDao.save(selected); // Save to binary file
                tableView.getItems().remove(selected); // Remove from UI
                showInfoDialog("Saved", "Flight saved to binary file.");
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        deleteButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                boolean success = ClientHandler.deleteFlight(selected.getFlightId());
                if (success) {
                    tableView.getItems().remove(selected);
                    showInfoDialog("Deleted", "Flight deleted from server.");
                } else {
                    showErrorDialog("Error", "Failed to delete flight.");
                }
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        getButton.setOnAction(e -> {
            DataModels selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showInfoDialog("Flight Info",
                        "ID: " + selected.getFlightId() + "\n" +
                                "From: " + selected.getOrigin() + "\n" +
                                "To: " + selected.getDestination() + "\n" +
                                "Price: $" + String.format("%.2f", selected.getPrice()) + "\n" +
                                "Duration: " + selected.getDuration() + " hours"
                );
            } else {
                showErrorDialog("Error", "No flight selected.");
            }
        });

        savedFlightsButton.setOnAction(e -> {
            try {
                new SavedFlightsScreen(tableView).start(new Stage());
            } catch (Exception ex) {
                showErrorDialog("Error", "Failed to open Saved Flights screen.");
            }
        });

        cheapestFlightButton.setOnAction(e -> findAndSaveFlight("cheapest"));
        shortestFlightButton.setOnAction(e -> findAndSaveFlight("shortest"));

        // Layout setup
        HBox topButtons = new HBox(10, cheapestFlightButton, shortestFlightButton);
        topButtons.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        HBox bottomButtons = new HBox(10, saveButton, deleteButton, getButton, savedFlightsButton, exitButton);
        bottomButtons.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setTop(topButtons);
        root.setBottom(bottomButtons);

        Scene scene = new Scene(root, 800, 600);
        try {
            // Try to load CSS with background image
            scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        } catch (Exception e) {
            // Fallback: no background if CSS fails
            System.err.println("Failed to load style.css - running without background.");
        }
        primaryStage.setScene(scene);
        primaryStage.setTitle("Flight Finder - Main Menu");
        primaryStage.show();
    }

    private void findAndSaveFlight(String type) {
        try {
            // Prompt for origin and destination
            TextInputDialog originDialog = new TextInputDialog();
            originDialog.setTitle("Flight Search");
            originDialog.setHeaderText("Enter Origin");
            originDialog.setContentText("Origin:");
            Optional<String> originInput = originDialog.showAndWait();
            if (!originInput.isPresent()) return;

            TextInputDialog destDialog = new TextInputDialog();
            destDialog.setTitle("Flight Search");
            destDialog.setHeaderText("Enter Destination");
            destDialog.setContentText("Destination:");
            Optional<String> destInput = destDialog.showAndWait();
            if (!destInput.isPresent()) return;

            String origin = originInput.get().toUpperCase().trim();
            String destination = destInput.get().toUpperCase().trim();

            // Validate origin and destination
            boolean originExists = flights.stream().anyMatch(f -> f.getOrigin().equalsIgnoreCase(origin));
            boolean destinationExists = flights.stream().anyMatch(f -> f.getDestination().equalsIgnoreCase(destination));
            if (!originExists || !destinationExists) {
                showErrorDialog("Input Error", "Origin or Destination does not exist.");
                return;
            }

            // Build the flight graph
            FlightGraph graph = new FlightGraph();
            for (DataModels flight : flights) {
                graph.addFlight(
                        flight.getOrigin(),
                        flight.getDestination(),
                        flight.getPrice(),
                        flight.getDuration(),
                        0 // Layover time
                );
            }

            // Select algorithm based on type
            IAlgoGraph algo = "cheapest".equals(type)
                    ? new com.flight_finder.algo.DijkstraCheapest()
                    : new com.flight_finder.algo.DijkstraLeastTime();

            // Find the best flight path
            List<String> path = algo.findFlightPath(graph, origin, destination);
            if (path.isEmpty()) {
                showErrorDialog("Error", "No path found.");
                return;
            }

            DataModels bestFlight = flights.stream()
                    .filter(flight -> flight.getOrigin().equals(path.get(0)) && flight.getDestination().equals(path.get(1)))
                    .min((f1, f2) ->
                            "cheapest".equals(type)
                                    ? Double.compare(f1.getPrice(), f2.getPrice())
                                    : Integer.compare(f1.getDuration(), f2.getDuration())
                    )
                    .orElse(null);

            if (bestFlight != null) {
                IDao<DataModels> savedDao = new MyDMFileImpl<>("saved_flights.bin");
                savedDao.save(bestFlight); // Save to binary file
                showInfoDialog("Best Flight Found",
                        "Selected Flight: ID " + bestFlight.getFlightId() +
                                ", From " + bestFlight.getOrigin() +
                                ", To " + bestFlight.getDestination() +
                                ", Price $" + String.format("%.2f", bestFlight.getPrice()) +
                                ", Duration " + bestFlight.getDuration() + " hours");
            } else {
                showErrorDialog("Error", "No direct flight found.");
            }
        } catch (Exception e) {
            showErrorDialog("Error", "An error occurred: " + e.getMessage());
        }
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