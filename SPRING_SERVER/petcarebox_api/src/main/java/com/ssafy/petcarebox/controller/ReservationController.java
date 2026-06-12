package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.dto.BookedReservationResponse;
import com.ssafy.petcarebox.dto.CreateReservationRequest;
import com.ssafy.petcarebox.dto.CreateReservationResponse;
import com.ssafy.petcarebox.domain.Reservation;
import com.ssafy.petcarebox.domain.ReservationItem;
import com.ssafy.petcarebox.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
        System.out.println("### ReservationController loaded: GET enabled ###");
    }

    @PostMapping
    public CreateReservationResponse create(@RequestBody CreateReservationRequest req) {
    	System.out.println(">>> createReservation req = " + req);
        Long reservationId = reservationService.createReservation(req);
        return new CreateReservationResponse(reservationId);
    }

    @GetMapping("/booked")
    public BookedReservationResponse booked(
            @RequestParam("userId") String userId,
            @RequestParam("storeId") Long storeId
    ) {
        Reservation reservation = reservationService.getBooked(userId, storeId);
        if (reservation == null) {
            return new BookedReservationResponse(null, List.of());
        }
        List<ReservationItem> items = reservationService.getItems(reservation.getId());
        return new BookedReservationResponse(reservation, items);
    }

    @GetMapping
    public List<Reservation> getReservations(@RequestParam("userId") String userId) {
        return reservationService.getReservationsByUserId(userId);
    }

    // ✅ 6번: GET /api/v1/reservations/{id}/items
    @GetMapping("/{reservationId}/items")
    public List<ReservationItem> getReservationItems(@PathVariable("reservationId") Long reservationId) {
        return reservationService.getItems(reservationId);
    }

    // ✅ 5번: PUT /api/v1/reservations/status
    public static class UpdateStatusRequest {
        private Long id;
        private String status;
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    @PutMapping("/status")
    public void updateReservationStatus(@RequestBody UpdateStatusRequest req) {
        if (req.getId() == null || req.getStatus() == null || req.getStatus().isBlank()) {
            throw new IllegalArgumentException("id and status are required");
        }
        System.out.println(">>> createReservation req = " + req);
        reservationService.updateStatus(req.getId(), req.getStatus());
    }
}
