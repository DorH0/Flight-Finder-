package com.hit.client.network;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hit.server.Body;
import com.hit.server.Headers;
import com.hit.server.Request;
import com.hit.server.Response;
import com.hit.dm.DataModels;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientHandler {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 34567;

    /**
     * Sends a request to save a flight.
     */
    public static boolean saveFlight(DataModels flight) {
        if (flight == null) {
            System.err.println("Error: Flight data is null.");
            return false;
        }

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            Request request = new Request();
            request.setHeaders(new Headers("flight/save"));
            request.setBody(new Body(flight));

            Gson gson = new Gson();
            try (
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                writer.println(gson.toJson(request));

                String jsonResponse = reader.readLine();
                Response response = gson.fromJson(jsonResponse, Response.class);

                return response != null && "success".equals(response.getHeaders().getAction());
            }
        } catch (IOException e) {
            System.err.println("Error saving flight: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sends a request to delete a flight by ID.
     */
    public static boolean deleteFlight(String flightId) {
        if (flightId == null || flightId.isEmpty()) {
            System.err.println("Error: Flight ID is null or empty.");
            return false;
        }

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            Request request = new Request();
            request.setHeaders(new Headers("flight/delete"));
            request.setBody(new Body(new DataModels(flightId, null, null, 0, 0)));

            Gson gson = new Gson();
            try (
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                writer.println(gson.toJson(request));

                String jsonResponse = reader.readLine();
                Response response = gson.fromJson(jsonResponse, Response.class);

                return response != null && "success".equals(response.getHeaders().getAction());
            }
        } catch (IOException e) {
            System.err.println("Error deleting flight: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sends a request to load a flight by ID.
     */
    public static DataModels loadFlight(String flightId) {
        if (flightId == null || flightId.isEmpty()) {
            System.err.println("Error: Flight ID is null or empty.");
            return null;
        }

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            Request request = new Request();
            request.setHeaders(new Headers("flight/get"));
            request.setBody(new Body(new DataModels(flightId, null, null, 0, 0)));

            Gson gson = new Gson();
            try (
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                writer.println(gson.toJson(request));

                String jsonResponse = reader.readLine();
                Response response = gson.fromJson(jsonResponse, Response.class);

                if (response != null && "success".equals(response.getHeaders().getAction())) {
                    return gson.fromJson(gson.toJson(response.getBody().getData()), DataModels.class);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading flight: " + e.getMessage());
        }

        return null;
    }

    /**
     * Sends a request to load all flights.
     */
    public static List<DataModels> loadAllFlights() {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            Request request = new Request();
            request.setHeaders(new Headers("flight/getAll"));
            request.setBody(new Body(null)); // No specific data needed for getAll

            Gson gson = new Gson();
            try (
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                writer.println(gson.toJson(request));

                String jsonResponse = reader.readLine();
                Response response = gson.fromJson(jsonResponse, Response.class);

                if (response != null && "success".equals(response.getHeaders().getAction())) {
                    return gson.fromJson(gson.toJson(response.getBody().getData()), new TypeToken<List<DataModels>>() {}.getType());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading flights: " + e.getMessage());
        }

        return new ArrayList<>();
    }
}