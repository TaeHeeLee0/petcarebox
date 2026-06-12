package com.ssafy.petcarebox.dto;
import com.ssafy.petcarebox.domain.Reservation;
import com.ssafy.petcarebox.domain.ReservationItem;

import java.util.List;

public class BookedReservationResponse {
    private final Reservation reservation;
    private final List<ReservationItem> reservationItems;

    public BookedReservationResponse(Reservation reservation, List<ReservationItem> reservationItems) {
        this.reservation = reservation;
        this.reservationItems = reservationItems;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public List<ReservationItem> getReservationItems() {
        return reservationItems;
    }
}
