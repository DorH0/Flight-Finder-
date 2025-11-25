package com.hit.server;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hit.decorator.LoggingInputStream;
import com.hit.decorator.LoggingOutputStream;
import com.hit.service.FlightFinderService;
import com.hit.dm.DataModels;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class HandleRequest implements Runnable {
    private final Socket clientSocket;
    private final FlightFinderService flightFinderService;

    public HandleRequest(Socket clientSocket, FlightFinderService flightFinderService) {
        this.clientSocket = clientSocket;
        this.flightFinderService = flightFinderService;
    }

    @Override
    public void run() {
        try (
                InputStream rawInput = clientSocket.getInputStream();
                OutputStream rawOutput = clientSocket.getOutputStream();
                InputStream loggedInput = new LoggingInputStream(rawInput);
                OutputStream loggedOutput = new LoggingOutputStream(rawOutput);
                BufferedReader reader = new BufferedReader(new InputStreamReader(loggedInput));
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(loggedOutput))
        ) {
            String jsonRequest = reader.readLine();
            if (jsonRequest == null || jsonRequest.trim().isEmpty()) {
                sendErrorResponse(writer, "Empty request");
                return;
            }

            Gson gson = new Gson();
            Request request = gson.fromJson(jsonRequest, new TypeToken<Request>() {}.getType());

            Response response = processRequest(request);

            String jsonResponse = gson.toJson(response);
            writer.write(jsonResponse);
            writer.newLine();
            writer.flush();

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Failed to close client socket");
            }
        }
    }

    private Response processRequest(Request request) {
        String action = request.getHeaders().getAction();
        Headers responseHeaders = new Headers("response");
        Body responseBody;

        try {
            switch (action) {
                case "saveFlight":
                case "flight/save":
                    Object saveObj = request.getBody().getData();
                    DataModels flightToSave = new Gson().fromJson(new Gson().toJsonTree(saveObj), DataModels.class);
                    flightFinderService.saveFlight(flightToSave);
                    responseHeaders.setHeader("action", "success");
                    responseBody = new Body(new DataModels("Flight saved successfully", null, null, 0, 0));
                    break;

                case "deleteFlight":
                case "flight/delete":
                    Object deleteObj = request.getBody().getData();
                    DataModels flightToDelete = new Gson().fromJson(new Gson().toJsonTree(deleteObj), DataModels.class);
                    flightFinderService.deleteFlight(flightToDelete);
                    responseHeaders.setHeader("action", "success");
                    responseBody = new Body(new DataModels("Flight deleted successfully", null, null, 0, 0));
                    break;

                case "restoreFlight":
                case "flight/get":
                    Object getObj = request.getBody().getData();
                    DataModels getDataModel = new Gson().fromJson(new Gson().toJsonTree(getObj), DataModels.class);
                    String id = getDataModel.getFlightId();
                    DataModels restored = flightFinderService.restoreFlight(id);
                    if (restored != null) {
                        responseHeaders.setHeader("action", "success");
                        responseBody = new Body(restored);
                    } else {
                        responseHeaders.setHeader("action", "error");
                        responseBody = new Body("Flight not found");
                    }
                    break;

                case "getAllFlights":
                    List<DataModels> flights = flightFinderService.getAllFlights();
                    responseHeaders.setHeader("action", "success");
                    responseBody = new Body(flights);
                    break;

                case "findCheapestPath":
                case "findShortestPath":
                    Object pathObj = request.getBody().getData();
                    DataModels pathData = new Gson().fromJson(new Gson().toJsonTree(pathObj), DataModels.class);
                    String origin = pathData.getOrigin();
                    String destination = pathData.getDestination();

                    List<String> path;
                    if ("findCheapestPath".equals(action)) {
                        path = flightFinderService.findCheapestPath(null, origin, destination);
                    } else {
                        path = flightFinderService.findShortestPath(null, origin, destination);
                    }

                    if (path != null && !path.isEmpty()) {
                        responseHeaders.setHeader("action", "success");
                        responseBody = new Body(path);
                    } else {
                        responseHeaders.setHeader("action", "error");
                        responseBody = new Body("No path found");
                    }
                    break;

                    // Unknown error
                default:
                    responseHeaders.setHeader("action", "error");
                    responseBody = new Body("Unknown action: " + action);
            }
            // Server error
        } catch (Exception e) {
            responseHeaders.setHeader("action", "error");
            responseBody = new Body("Server error: " + e.getMessage());
            e.printStackTrace();
        }

        // Action and status
        return new Response().setHeaders(responseHeaders).setBody(responseBody);
    }

    private void sendErrorResponse(BufferedWriter writer, String message) throws IOException {
        Response errorResponse = new Response();
        Headers headers = new Headers("error");
        headers.setHeader("action", "error");

        Body body = new Body(message);

        errorResponse.setHeaders(headers).setBody(body);

        writer.write(new Gson().toJson(errorResponse));
        writer.newLine();
    }
}