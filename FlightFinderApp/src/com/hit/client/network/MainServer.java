package com.hit.client.network;

import com.hit.client.view.MainMenu;
import com.hit.server.Server;
import java.util.concurrent.CountDownLatch;

public class MainServer {

    public static void main(String[] args) {
        int port = 34567;

        // Start server in a separate thread
        System.out.println("Starting server...");
        CountDownLatch serverStartedLatch = new CountDownLatch(1);

        Thread serverThread = new Thread(() -> {
            try {
                Server server = new Server(port);
                server.run();
                serverStartedLatch.countDown();
            } catch (Exception e) {
                System.err.println("Failed to start server: " + e.getMessage());
                e.printStackTrace();
            }
        });

        serverThread.start();

        try {
            // Wait for server to start
            serverStartedLatch.await();
            System.out.println("Server is running on port " + port);
            System.out.println("Starting client...");

            // Launch the JavaFX application
            MainMenu.launch(MainMenu.class, args);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for server to start.");
        }
    }
}