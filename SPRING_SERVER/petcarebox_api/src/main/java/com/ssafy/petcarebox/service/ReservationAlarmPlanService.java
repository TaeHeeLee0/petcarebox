package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.mapper.ReservationNotificationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class ReservationAlarmPlanService {

    private final ReservationNotificationMapper reservationNotificationMapper;

    public ReservationAlarmPlanService(ReservationNotificationMapper reservationNotificationMapper) {
        this.reservationNotificationMapper = reservationNotificationMapper;
    }

    /**
     * 예약시간(reservedAt) 기준으로 알림 스케줄 생성
     * 요구사항: 4시간 전 알림
     */
    @Transactional
    public void createPlans(Long reservationId, String userId, Long reservedAt) {
        if (reservationId == null || userId == null || reservedAt == null) return;

        long now = System.currentTimeMillis();

        // ✅ [수정] 4시간 전 알림 계획 추가 (H-4)
        createOne(reservationId, userId, reservedAt - 4 * 60 * 60 * 1000L, "H-4", now);
        
        // (필요하다면 기존 3, 2, 1시간 전 알림도 유지 가능)
        // createOne(reservationId, userId, reservedAt - 3 * 60 * 60 * 1000L, "H-3", now);
        // createOne(reservationId, userId, reservedAt - 1 * 60 * 60 * 1000L, "H-1", now);
    }

    private void createOne(Long reservationId, String userId, long sendAt, String type, long now) {
        // 이미 지나간 시간이면 스킵
        if (sendAt <= now) return;

        // Mapper의 파라미터가 Map<String, Object> 형태이므로 맞춰줍니다.
        Map<String, Object> param = Map.of(
            "reservationId", reservationId,
            "userId", userId,
            "sendAt", sendAt,
            "type", type,
            "createdAt", now,
            "updatedAt", now
        );

        reservationNotificationMapper.insertPlan(param);
    }
}