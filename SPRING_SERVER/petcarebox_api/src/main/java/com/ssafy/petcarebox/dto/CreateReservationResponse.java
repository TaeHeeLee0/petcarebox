package com.ssafy.petcarebox.dto;

public class CreateReservationResponse {
    private Long reservationId;

    public CreateReservationResponse() {}

    public CreateReservationResponse(Long reservationId) {
        this.reservationId = reservationId;
    }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
}
