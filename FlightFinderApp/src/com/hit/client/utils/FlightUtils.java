package com.hit.client.utils;

import com.hit.dm.DataModels;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FlightUtils {
    private static final String[] AIRPORTS = {"NYC", "LAX", "SFO", "TLV", "PAR", "BER", "BNK", "LHR"};
    private static final Random RANDOM = new Random();

    /**
     * Generates a list of random flights.
     *
     * @param count The number of flights to generate.
     * @return A list of randomly generated flights.
     */
    public static List<DataModels> generateRandomFlights(int count) {
        List<DataModels> flights = new ArrayList<>();
        Random random = new Random();

        // Generate 8 random flights
        for (int i = 0; i < count - 2; i++) {
            String flightId = "F" + (i + 1);
            String origin = AIRPORTS[random.nextInt(AIRPORTS.length)];
            String destination = AIRPORTS[random.nextInt(AIRPORTS.length)];
            while (destination.equals(origin)) {
                destination = AIRPORTS[random.nextInt(AIRPORTS.length)];
            }
            int duration = random.nextInt(10) + 1;
            double price = Math.round((random.nextDouble() * 500 + 50) * 100.0) / 100.0; // 2 decimal places
            flights.add(new DataModels(flightId, origin, destination, duration, price));
        }

        // Add 2 duplicate flights between NYC and LAX
        flights.add(new DataModels("F9", "NYC", "LAX", 5, 300.0));
        flights.add(new DataModels("F10", "NYC", "LAX", 4, 250.0));

        return flights;
    }
}