package com.hit.server;

import com.hit.IDao.MyDMFileImpl;
import com.hit.service.FlightFinderService;
import com.flight_finder.algo.DijkstraLeastTime;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server implements Runnable {
    private final int port;
    private ServerSocket serverSocket;

    public Server(int port) {
        this.port = port;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);

            // Initialize FlightFinderService with MyDMFileImpl and DijkstraLeastTime
            FlightFinderService flightFinderService = new FlightFinderService(
                    new MyDMFileImpl<>("data_source.txt"),
                    new DijkstraLeastTime()
            );

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());

                // Pass FlightFinderService to HandleRequest
                new Thread(new HandleRequest(clientSocket, flightFinderService)).start();
            }
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
        } finally {
            if (serverSocket != null) {
                try {
                    serverSocket.close();
                } catch (IOException e) {
                    System.err.println("Error closing server socket: " + e.getMessage());
                }
            }
        }
    }
}