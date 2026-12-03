package com.flightreservation.controller;

import com.flightreservation.data.ReservationDAO;
import com.flightreservation.data.SeatDAO;
import com.flightreservation.model.Payment;
import com.flightreservation.model.PaymentStatus;
import com.flightreservation.model.Reservation;
import com.flightreservation.model.ReservationStatus;
import com.flightreservation.model.Seat;

import java.util.List;
import java.util.UUID;

/**
 * Controller coordinating flight reservation creation, cancellation, and modification.
 * Stereotype: <<control>>
 */
public class BookingController {
    private final ReservationDAO reservationDAO;
    private final SeatDAO seatDAO;

    public BookingController() {
        this.reservationDAO = new ReservationDAO();
        this.seatDAO = new SeatDAO();
    }

    public Reservation createBooking(int customerId, int flightId, int seatId,
                                     String cardNumberMasked, double finalAmount) {
        Seat seat = seatDAO.getSeatById(seatId);
        if (seat == null || !seat.isAvailable()) {
            return null;
        }

        // Generate unique booking confirmation code (e.g. BK-A1B2C3)
        String bookingCode = "BK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Reservation reservation = new Reservation(0, bookingCode, customerId, flightId, seatId, null, ReservationStatus.CONFIRMED);
        Payment payment = new Payment(0, 0, finalAmount, cardNumberMasked, null, PaymentStatus.COMPLETED);

        return reservationDAO.createReservationWithPayment(reservation, payment);
    }

    public boolean cancelBooking(int reservationId) {
        return reservationDAO.cancelReservation(reservationId);
    }

    public boolean modifyBookingSeat(int reservationId, int newSeatId) {
        return modifyBookingSeat(reservationId, newSeatId, false);
    }

    public boolean modifyBookingSeat(int reservationId, int newSeatId, boolean restrictToSameClass) {
        if (restrictToSameClass) {
            Reservation res = reservationDAO.getReservationById(reservationId);
            Seat newSeat = seatDAO.getSeatById(newSeatId);
            if (res == null || res.getSeat() == null || newSeat == null) {
                return false;
            }
            if (res.getSeat().getSeatClass() != newSeat.getSeatClass()) {
                return false;
            }
        }
        return reservationDAO.modifyReservationSeat(reservationId, newSeatId);
    }

    public List<Reservation> getCustomerReservations(int customerId) {
        return reservationDAO.getReservationsByCustomerId(customerId);
    }

    public List<Reservation> getAllReservations() {
        return reservationDAO.getAllReservations();
    }
}
