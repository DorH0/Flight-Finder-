package com.hit.Tests;

import com.google.gson.Gson;
import com.hit.server.Body;
import com.hit.server.Headers;
import com.hit.server.Request;
import com.hit.server.Response;
import com.hit.dm.DataModels;
import org.junit.jupiter.api.*;

import java.io.*;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

class ServerSideTest {
    private static final int TEST_PORT = 34567;
    private static Thread serverThread;

    @BeforeAll
    static void startServer() {
        com.hit.server.Server server = new com.hit.server.Server(TEST_PORT);
        serverThread = new Thread(server);
        serverThread.start();
        try {
            Thread.sleep(1000); // Give the server time to start
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterAll
    static void stopServer() {
        serverThread.interrupt();
    }

    @Test
    void testSaveFlight() throws IOException {
        Request request = createRequest("flight/save", new Body(new DataModels("F1", "NYC", "LAX", 5, 300.0)));
        Response response = sendRequest(request);

        assertNotNull(response);
        assertEquals("success", response.getHeaders().getAction());
        assertTrue(response.getBody().getData().toString().contains("Flight saved successfully"));
    }

    @Test
    void testGetFlight() throws IOException {
        Request saveRequest = createRequest("flight/save", new Body(new DataModels("F2", "LAX", "SFO", 2, 100.0)));
        sendRequest(saveRequest);

        Request getRequest = createRequest("flight/get", new Body(new DataModels("F2", null, null, 0, 0)));
        Response response = sendRequest(getRequest);

        assertNotNull(response);
        assertEquals("success", response.getHeaders().getAction());


        Object dataObj = response.getBody().getData();
        DataModels flight = new Gson().fromJson(new Gson().toJsonTree(dataObj), DataModels.class);

        assertNotNull(flight);
        assertEquals("F2", flight.getFlightId());
        assertEquals("LAX", flight.getOrigin());
        assertEquals("SFO", flight.getDestination());
    }
    @Test
    void testDeleteFlight() throws IOException {
        Request saveRequest = createRequest("flight/save", new Body(new DataModels("F3", "NYC", "SFO", 7, 400.0)));
        sendRequest(saveRequest);

        Request deleteRequest = createRequest("flight/delete", new Body(new DataModels("F3", "NYC", "SFO", 7, 400.0)));
        Response response = sendRequest(deleteRequest);

        assertNotNull(response);
        assertEquals("success", response.getHeaders().getAction());
        assertTrue(response.getBody().getData().toString().contains("Flight deleted successfully"));
    }

    private Request createRequest(String action, Body body) {
        Request request = new Request();
        request.setHeaders(new Headers(action));
        request.setBody(body);
        return request;
    }

    private Response sendRequest(Request request) throws IOException {
        Gson gson = new Gson();
        try (Socket socket = new Socket("localhost", TEST_PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println(gson.toJson(request));
            String jsonResponse = reader.readLine();
            return gson.fromJson(jsonResponse, Response.class);
        }
    }
}