package com.hit.dm;

import java.io.Serializable;

public class DataModels implements Serializable {
    private static final long serialVersionUID = 1L; // Add a serialVersionUID for version control

    private String flightId;
    private String origin;
    private String destination;
    private int duration;
    private double price;

    public DataModels(String flightId, String origin, String destination, int duration, double price) {
        this.flightId = flightId;
        this.origin = origin;
        this.destination = destination;
        this.duration = duration;
        this.price = price;
    }

    public DataModels() {}

    public String getFlightId() {
        return flightId;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public int getDuration() {
        return duration;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DataModels other = (DataModels) obj;
        return flightId.equals(other.flightId); // Use unique ID as equality key
    }

    @Override
    public int hashCode() {
        return flightId.hashCode();
    }

    // Override toString for better debugging
    @Override
    public String toString() {
        return "DataModels{" +
                "flightId='" + flightId + '\'' +
                ", origin='" + origin + '\'' +
                ", destination='" + destination + '\'' +
                ", duration=" + duration +
                ", price=" + price +
                '}';
    }
}