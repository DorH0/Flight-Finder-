package com.hit.client.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class DeleteFlightScreen extends Application {

    @Override
    public void start(Stage primaryStage) {
        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);

        Label flightIdLabel = new Label("Flight ID:");
        TextField flightIdField = new TextField();
        Button deleteButton = new Button("Delete Flight");
        Label statusLabel = new Label();

        deleteButton.setOnAction(e -> {
            String flightId = flightIdField.getText();
            try {
                boolean success = com.hit.client.network.ClientHandler.deleteFlight(flightId);
                if (success) {
                    statusLabel.setText("Flight deleted successfully!");
                } else {
                    statusLabel.setText("Failed to delete flight.");
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });

        grid.add(flightIdLabel, 0, 0);
        grid.add(flightIdField, 1, 0);
        grid.add(deleteButton, 1, 1);
        grid.add(statusLabel, 1, 2);

        Scene scene = new Scene(grid, 400, 300);
        primaryStage.setTitle("Delete Flight");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}