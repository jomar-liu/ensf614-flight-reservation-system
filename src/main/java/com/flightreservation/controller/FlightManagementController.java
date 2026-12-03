package com.flightreservation.controller;

import com.flightreservation.data.FlightDAO;
import com.flightreservation.model.Flight;

/**
 * Controller coordinating flight, route, and schedule management (Admin use cases).
 * Stereotype: <<control>>
 */
public class FlightManagementController {
    private final FlightDAO flightDAO;

    public FlightManagementController() {
        this.flightDAO = new FlightDAO();
    }

    public boolean addFlight(Flight flight) {
        if (flight == null || flight.getFlightNumber() == null || flight.getFlightNumber().trim().isEmpty()) {
            return false;
        }
        int id = flightDAO.addFlight(flight);
        return id > 0;
    }

    public boolean updateFlight(Flight flight) {
        if (flight == null || flight.getFlightId() <= 0) {
            return false;
        }
        return flightDAO.updateFlight(flight);
    }

    public boolean removeFlight(int flightId) {
        return flightDAO.deleteFlight(flightId);
    }
}
