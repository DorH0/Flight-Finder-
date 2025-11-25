package com.hit.service;

import com.hit.IDao.IDao;
import com.hit.dm.DataModels;
import com.flight_finder.algo.IAlgoGraph;
import com.flight_finder.model.FlightGraph;
import java.util.List;

public class FlightFinderService {
    private final IDao<DataModels> flightDao;
    private final IAlgoGraph algoGraph;

    //Contractors
    public FlightFinderService(IDao<DataModels> flightDao, IAlgoGraph algoGraph) {
        this.flightDao = flightDao;
        this.algoGraph = algoGraph;
    }

    // Abstract methods
    public List<String> findCheapestPath(FlightGraph graph, String origin, String destination) {
        return algoGraph.findFlightPath(graph, origin, destination);
    }

    public List<String> findShortestPath(FlightGraph graph, String origin, String destination) {
        return algoGraph.findFlightPath(graph, origin, destination);
    }

    public void saveFlight(DataModels flight) {
        flightDao.save(flight);
    }

    public void deleteFlight(DataModels flight) {
        flightDao.delete(flight);
    }

    public DataModels restoreFlight(String id) {
        return flightDao.restore(id);
    }

    public List<DataModels> getAllFlights() {
        return flightDao.getAll();
    }
}