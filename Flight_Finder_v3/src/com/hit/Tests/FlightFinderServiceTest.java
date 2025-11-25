package com.hit.Tests;

import com.hit.IDao.IDao;
import com.hit.dm.DataModels;
import com.flight_finder.algo.DijkstraLeastTime;
import com.flight_finder.algo.IAlgoGraph;
import com.flight_finder.model.FlightGraph;
import com.hit.IDao.MyDMFileImpl;
import com.hit.service.FlightFinderService;
import java.io.FileWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FlightFinderServiceTest {
    private static final String TEST_FILE_PREFIX = "test_data_";
    private static int testCounter = 0;
    private String testFileName;
    private FlightFinderService flightFinderService;
    private IDao<DataModels> flightDao;
    private IAlgoGraph algoGraph;
    private FlightGraph flightGraph;

    @BeforeEach
    void setUp() throws IOException {
        String testFileName = "test_data_" + System.currentTimeMillis() + ".txt"; // Unique file for each test
        clearTestDatabase(testFileName);
        flightDao = new MyDMFileImpl<>(testFileName);
        algoGraph = new DijkstraLeastTime();
        flightFinderService = new FlightFinderService(flightDao, algoGraph);

        flightGraph = new FlightGraph();
        flightGraph.addFlight("NYC", "LAX", 300.0, 5, 0);
        flightGraph.addFlight("LAX", "SFO", 100.0, 2, 0);
        flightGraph.addFlight("NYC", "SFO", 400.0, 7, 0);

        flightDao.save(new DataModels("F1", "NYC", "LAX", 5, 300.0));
        flightDao.save(new DataModels("F2", "LAX", "SFO", 2, 100.0));
        flightDao.save(new DataModels("F3", "NYC", "SFO", 7, 400.0));
    }

    private void clearTestDatabase(String fileName) throws IOException {
        File file = new File(fileName);
        if (file.exists()) {
            file.delete();
        }
        file.createNewFile();
    }

    @Test
    void testFindShortestPath() {
        try {
            List<String> result = flightFinderService.findShortestPath(flightGraph, "NYC", "SFO");
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("NYC", result.get(0));
            assertEquals("SFO", result.get(1));
            logTestResult("testFindShortestPath", "Passed");
        } catch (AssertionError e) {
            logTestResult("testFindShortestPath", "Failed");
            throw e;
        }
    }

    @Test
    void testFindCheapestPath() {
        try {
            List<String> result = flightFinderService.findCheapestPath(flightGraph, "NYC", "SFO");
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("NYC", result.get(0));
            assertEquals("SFO", result.get(1));
            logTestResult("testFindCheapestPath", "Passed");
        } catch (AssertionError e) {
            logTestResult("testFindCheapestPath", "Failed");
            throw e;
        }
    }

    @Test
    void testSaveAndRestoreFlight() {
        try {
            DataModels newFlight = new DataModels("F4", "SFO", "SEA", 3, 150.0);
            flightFinderService.saveFlight(newFlight);
            DataModels restoredFlight = flightFinderService.restoreFlight("F4");
            assertNotNull(restoredFlight);
            assertEquals("F4", restoredFlight.getFlightId());
            assertEquals("SFO", restoredFlight.getOrigin());
            assertEquals("SEA", restoredFlight.getDestination());
            assertEquals(3, restoredFlight.getDuration());
            assertEquals(150.0, restoredFlight.getPrice(), 0.01);
            logTestResult("testSaveAndRestoreFlight", "Passed");
        } catch (AssertionError e) {
            logTestResult("testSaveAndRestoreFlight", "Failed");
            throw e;
        }
    }

    @Test
    void testDeleteFlight() {
        try {
            DataModels flightToDelete = new DataModels("F1", "NYC", "LAX", 5, 300.0);
            flightFinderService.deleteFlight(flightToDelete);
            DataModels restoredFlight = flightFinderService.restoreFlight("F1");
            assertNull(restoredFlight);
            logTestResult("testDeleteFlight", "Passed");
        } catch (AssertionError e) {
            logTestResult("testDeleteFlight", "Failed");
            throw e;
        }
    }

    @Test
    void testGetAllFlights() {
        try {
            List<DataModels> allFlights = flightFinderService.getAllFlights();
            assertNotNull(allFlights);
            assertEquals(3, allFlights.size());
            logTestResult("testGetAllFlights", "Passed");
        } catch (AssertionError e) {
            logTestResult("testGetAllFlights", "Failed");
            throw e;
        }
    }

    private void logTestResult(String testName, String result) {
        try (FileWriter writer = new FileWriter("test_output.txt", true)) {
            writer.write(testName + ": " + result + "\n");
        } catch (IOException e) {
            System.err.println("Failed to write test output to file.");
            e.printStackTrace();
        }
    }
}
