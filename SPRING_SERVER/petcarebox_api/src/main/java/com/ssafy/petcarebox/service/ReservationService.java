package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Reservation;
import com.ssafy.petcarebox.domain.ReservationItem;
import com.ssafy.petcarebox.dto.CreateReservationRequest;
import com.ssafy.petcarebox.domain.Store;
import com.ssafy.petcarebox.mapper.ReservationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ssafy.petcarebox.mapper.StoreMapper;

import java.util.Collections;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Service
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final ReservationAlarmPlanService reservationAlarmPlanService;
    private final FcmSendService fcmSendService;
    private final StoreMapper storeMapper;

    public ReservationService(ReservationMapper reservationMapper,
                              ReservationAlarmPlanService reservationAlarmPlanService,
                              FcmSendService fcmSendService,
                              StoreMapper storeMapper) {
        this.reservationMapper = reservationMapper;
        this.reservationAlarmPlanService = reservationAlarmPlanService;
        this.fcmSendService = fcmSendService;
        this.storeMapper = storeMapper;
    }

    public List<Reservation> getReservationsByUserId(String userId) {
        return reservationMapper.findReservationsByUserId(userId);
    }

    @Transactional
    public Long createReservation(CreateReservationRequest req) {

        long now = System.currentTimeMillis();

        // 1. 예약 정보 공통 저장
        Reservation reservation = new Reservation();
        reservation.setUserId(req.getUserId());
        reservation.setStoreId(req.getStoreId());
        reservation.setService(req.getService());
        
        // ✅ [수정] Null 체크를 먼저 해야 에러가 안 납니다!
        if (req.getReservedAt() == null || req.getReservedAt() == 0) {
            reservation.setReservedAt(now); // 날짜 없으면 현재 시간
        } else {
            reservation.setReservedAt(req.getReservedAt());
        }
        
        reservation.setStatus("BOOKED");
        reservation.setMemo(req.getMemo());
        reservation.setCreatedAt(now);

        reservationMapper.insertReservation(reservation);
        Long reservationId = reservation.getId();

        // 2. [구분] 병원 예약일 때만 알림
        if ("HOSPITAL_BOOKING".equals(req.getService())) {
            
            // 2-1. 예약 알림 플랜 생성
            reservationAlarmPlanService.createPlans(
                    reservationId,
                    reservation.getUserId(),
                    reservation.getReservedAt()
            );

            // 2-2. "병원 예약 확정" 알림 발송
            try {
                String storeName = "병원";
                // StoreMapper가 잘 추가되었다면 에러 안 남
                Store store = storeMapper.findById(req.getStoreId()); 
                if (store != null) storeName = store.getName();

                SimpleDateFormat sdf = new SimpleDateFormat("M월 d일 H시 m분", Locale.KOREA);
                String timeString = sdf.format(new Date(reservation.getReservedAt()));

                String body = timeString + "에 " + storeName + " 예약이 확정되었습니다.";
                fcmSendService.sendToUser(req.getUserId(), "병원 예약 완료", body);

            } catch (Exception e) {
                e.printStackTrace();
            }
        } 
        // 상품 주문(ORDER)이나 픽업(PICKUP)은 별도 알림 없음 (조용히 성공)

        // 3. 상품 아이템 저장
        if (req.getItems() != null && !req.getItems().isEmpty()) {
            for (CreateReservationRequest.Item item : req.getItems()) {
                ReservationItem ri = new ReservationItem();
                ri.setReservationId(reservationId);
                ri.setProductId(item.getProductId());
                ri.setQuantity(item.getQuantity());
                ri.setCreatedAt(now);
                reservationMapper.insertReservationItem(ri);
            }
        }

        return reservationId;
    }
    
    // ... 나머지 메소드들 (getBooked, getItems, updateStatus) 그대로 유지 ...
    public Reservation getBooked(String userId, Long storeId) {
        return reservationMapper.findBookedReservation(userId, storeId);
    }
    public List<ReservationItem> getItems(Long reservationId) {
        if (reservationId == null) return Collections.emptyList();
        return reservationMapper.findReservationItems(reservationId);
    }
    public void updateStatus(Long id, String status) {
        if (id == null) return;
        reservationMapper.updateReservationStatus(id, status);
    }
}